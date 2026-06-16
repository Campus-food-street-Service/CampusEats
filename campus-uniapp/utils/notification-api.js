import { get, put } from './request.js'

export function getNotifications(pageNum = 1, pageSize = 20) {
  return get('/api/notification/list', { pageNum, pageSize })
}

export function getUnreadCount() {
  return get('/api/notification/unread-count')
}

export function markAsRead(id) {
  return put(`/api/notification/${id}/read`)
}

export function markAllAsRead() {
  return put('/api/notification/read-all')
}
