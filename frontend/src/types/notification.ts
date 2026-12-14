export interface NotificationRow {
  id: number
  type: string
  title: string
  content: string
  relatedType?: string
  relatedId?: number
  isRead: number
  readAt?: string
  createdAt: string
}

export interface NotificationTicket {
  ticket: string
  expiresInSeconds: number
}

