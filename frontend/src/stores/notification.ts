import { computed, ref } from 'vue'
import { defineStore } from 'pinia'

import { notificationApi } from '../api/notification'
import type { NotificationRow } from '../types/notification'
import { useAuthStore } from './auth'

export const useNotificationStore = defineStore('notification', () => {
  const items = ref<NotificationRow[]>([])
  const unreadCount = ref(0)
  const loading = ref(false)
  const connected = ref(false)

  let eventSource: EventSource | null = null
  let reconnectTimer: number | null = null
  let pollingTimer: number | null = null
  let manuallyClosed = false

  const hasUnread = computed(() => unreadCount.value > 0)

  async function refresh() {
    loading.value = true
    try {
      const [page, unread] = await Promise.all([
        notificationApi.page(1, 20),
        notificationApi.unreadCount(),
      ])
      items.value = page.records
      unreadCount.value = unread.count
    } finally {
      loading.value = false
    }
  }

  async function connect() {
    const auth = useAuthStore()
    manuallyClosed = false
    if (!auth.token || eventSource || manuallyClosed) {
      return
    }
    try {
      const ticket = await notificationApi.ticket()
      const source = new EventSource(
        `/api/notifications/stream?ticket=${encodeURIComponent(ticket.ticket)}`,
      )
      eventSource = source

      source.addEventListener('connected', () => {
        connected.value = true
      })

      source.addEventListener('notification', (event) => {
        try {
          const notification = JSON.parse(
            (event as MessageEvent<string>).data,
          ) as NotificationRow
          if (!items.value.some((item) => item.id === notification.id)) {
            items.value.unshift(notification)
            items.value = items.value.slice(0, 20)
            if (notification.isRead === 0) {
              unreadCount.value += 1
            }
          }
        } catch {
          // Ignore malformed real-time events.
        }
      })

      source.onerror = () => {
        connected.value = false
        source.close()
        if (eventSource === source) {
          eventSource = null
        }
        scheduleReconnect()
      }
    } catch {
      connected.value = false
      scheduleReconnect()
    }
  }

  function scheduleReconnect() {
    const auth = useAuthStore()
    if (manuallyClosed || !auth.token || reconnectTimer !== null) {
      return
    }
    reconnectTimer = window.setTimeout(() => {
      reconnectTimer = null
      void connect()
    }, 3000)
  }

  function startPolling() {
    if (pollingTimer !== null) {
      return
    }
    pollingTimer = window.setInterval(() => {
      const auth = useAuthStore()
      if (!auth.token) {
        return
      }
      void notificationApi
        .unreadCount()
        .then((result) => {
          unreadCount.value = result.count
        })
        .catch(() => undefined)
    }, 30000)
  }

  function disconnect() {
    manuallyClosed = true
    connected.value = false
    eventSource?.close()
    eventSource = null
    if (reconnectTimer !== null) {
      window.clearTimeout(reconnectTimer)
      reconnectTimer = null
    }
    if (pollingTimer !== null) {
      window.clearInterval(pollingTimer)
      pollingTimer = null
    }
  }

  function reset() {
    items.value = []
    unreadCount.value = 0
  }

  async function markRead(notificationId: number) {
    const item = items.value.find((entry) => entry.id === notificationId)
    if (!item || item.isRead === 1) {
      return
    }
    await notificationApi.markRead(notificationId)
    item.isRead = 1
    item.readAt = new Date().toISOString()
    unreadCount.value = Math.max(0, unreadCount.value - 1)
  }

  async function markAllRead() {
    await notificationApi.markAllRead()
    items.value.forEach((item) => {
      item.isRead = 1
    })
    unreadCount.value = 0
  }

  return {
    items,
    unreadCount,
    loading,
    connected,
    hasUnread,
    refresh,
    connect,
    startPolling,
    disconnect,
    reset,
    markRead,
    markAllRead,
  }
})

