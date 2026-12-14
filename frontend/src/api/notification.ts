import { request } from './http'
import type { NotificationRow, NotificationTicket } from '../types/notification'
import type { PageResult } from '../types/organization'

export const notificationApi = {
  ticket() {
    return request<NotificationTicket>({
      method: 'post',
      url: '/notifications/ticket',
    })
  },

  page(page = 1, size = 20) {
    return request<PageResult<NotificationRow>>({
      method: 'get',
      url: '/notifications',
      params: { page, size },
    })
  },

  unreadCount() {
    return request<{ count: number }>({
      method: 'get',
      url: '/notifications/unread-count',
    })
  },

  markRead(notificationId: number) {
    return request<void>({
      method: 'post',
      url: `/notifications/${notificationId}/read`,
    })
  },

  markAllRead() {
    return request<void>({
      method: 'post',
      url: '/notifications/read-all',
    })
  },
}

