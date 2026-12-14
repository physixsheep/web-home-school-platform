<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRouter } from 'vue-router'

import { useAuthStore } from '../stores/auth'
import { useNotificationStore } from '../stores/notification'
import type { NotificationRow } from '../types/notification'

const router = useRouter()
const auth = useAuthStore()
const notifications = useNotificationStore()
const popoverVisible = ref(false)

const roleRoutes: Record<string, Record<string, string>> = {
  ADMIN: {
    NOTICE: '/admin/notices',
    ASSIGNMENT: '/admin/home',
    LEAVE: '/admin/leaves',
    MESSAGE: '/admin/messages',
    GROWTH: '/admin/growth-records',
  },
  TEACHER: {
    NOTICE: '/teacher/notices/read',
    ASSIGNMENT: '/teacher/assignments',
    LEAVE: '/teacher/leaves',
    MESSAGE: '/teacher/messages',
    GROWTH: '/teacher/growth-records',
  },
  STUDENT: {
    NOTICE: '/student/notices',
    ASSIGNMENT: '/student/assignments',
    LEAVE: '/student/leaves',
    MESSAGE: '/student/messages',
    GROWTH: '/student/growth-records',
  },
  PARENT: {
    NOTICE: '/parent/notices',
    ASSIGNMENT: '/parent/assignments',
    LEAVE: '/parent/leaves',
    MESSAGE: '/parent/messages',
    GROWTH: '/parent/growth-records',
  },
}

const currentRole = computed(() => auth.primaryRole || '')

async function onShow() {
  await notifications.refresh()
}

async function openNotification(item: NotificationRow) {
  await notifications.markRead(item.id)
  popoverVisible.value = false
  const target = item.relatedType
    ? roleRoutes[currentRole.value]?.[item.relatedType]
    : undefined
  await router.push(target || auth.roleHome)
}

function formatTime(value: string) {
  return new Date(value).toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    hour12: false,
  })
}
</script>

<template>
  <ElPopover
    v-model:visible="popoverVisible"
    placement="bottom-end"
    :width="380"
    trigger="click"
    popper-class="notification-popover"
    @show="onShow"
  >
    <template #reference>
      <ElBadge
        :value="notifications.unreadCount"
        :hidden="notifications.unreadCount === 0"
        :max="99"
      >
        <button class="notification-button" type="button" aria-label="即时通知">
          <span class="bell-shape" />
          <span class="live-dot" :class="{ online: notifications.connected }" />
        </button>
      </ElBadge>
    </template>

    <div class="notification-panel">
      <header>
        <div>
          <strong>通知消息</strong>
          <span>{{ notifications.unreadCount }} 条未读</span>
        </div>
        <ElButton
          v-if="notifications.unreadCount > 0"
          link
          type="primary"
          @click="notifications.markAllRead"
        >
          全部已读
        </ElButton>
      </header>

      <div v-loading="notifications.loading" class="notification-list">
        <button
          v-for="item in notifications.items"
          :key="item.id"
          class="notification-item"
          :class="{ unread: item.isRead === 0 }"
          type="button"
          @click="openNotification(item)"
        >
          <span class="item-dot" />
          <div>
            <strong>{{ item.title }}</strong>
            <p>{{ item.content }}</p>
            <small>{{ formatTime(item.createdAt) }}</small>
          </div>
        </button>
        <ElEmpty
          v-if="!notifications.loading && notifications.items.length === 0"
          description="暂无通知"
          :image-size="54"
        />
      </div>
    </div>
  </ElPopover>
</template>

<style scoped>
.notification-button {
  position: relative;
  display: grid;
  width: 38px;
  height: 38px;
  padding: 0;
  place-items: center;
  border: 1px solid #dfe6ef;
  border-radius: 11px;
  color: var(--brand-primary);
  background: #fff;
  cursor: pointer;
}

.bell-shape {
  position: relative;
  width: 14px;
  height: 14px;
  border: 2px solid currentColor;
  border-radius: 8px 8px 4px 4px;
}

.bell-shape::before {
  position: absolute;
  top: -4px;
  left: 50%;
  width: 4px;
  height: 3px;
  border-radius: 3px 3px 0 0;
  background: currentColor;
  content: "";
  transform: translateX(-50%);
}

.bell-shape::after {
  position: absolute;
  bottom: -5px;
  left: 50%;
  width: 5px;
  height: 2px;
  border-radius: 0 0 4px 4px;
  background: currentColor;
  content: "";
  transform: translateX(-50%);
}

.live-dot {
  position: absolute;
  right: 5px;
  bottom: 5px;
  width: 7px;
  height: 7px;
  border: 2px solid #fff;
  border-radius: 50%;
  background: #aeb8c6;
}

.live-dot.online {
  background: #31a36f;
}

.notification-panel header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 4px 4px 13px;
  border-bottom: 1px solid #edf1f7;
}

.notification-panel header strong,
.notification-panel header span {
  display: block;
}

.notification-panel header strong {
  color: #20324e;
  font-size: 15px;
}

.notification-panel header span {
  margin-top: 5px;
  color: #8a96a8;
  font-size: 11px;
}

.notification-list {
  max-height: 430px;
  overflow-y: auto;
  padding-top: 8px;
}

.notification-item {
  display: grid;
  width: 100%;
  grid-template-columns: 9px 1fr;
  gap: 10px;
  padding: 12px 7px;
  border: 0;
  border-bottom: 1px solid #f0f3f8;
  color: inherit;
  background: transparent;
  text-align: left;
  cursor: pointer;
}

.notification-item:hover {
  background: var(--brand-soft);
}

.item-dot {
  width: 7px;
  height: 7px;
  margin-top: 6px;
  border-radius: 50%;
  background: #cfd7e3;
}

.notification-item.unread .item-dot {
  background: var(--brand-primary);
}

.notification-item strong {
  color: #263a58;
  font-size: 13px;
}

.notification-item p {
  display: -webkit-box;
  overflow: hidden;
  margin: 5px 0;
  color: #738197;
  font-size: 12px;
  line-height: 1.55;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 2;
}

.notification-item small {
  color: #9aa5b5;
  font-size: 10px;
}
</style>

