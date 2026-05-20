import request from '@/utils/request'

export function fetchNotifications(params) {
  return request.get('/notifications', { params })
}

export function fetchUnreadCount() {
  return request.get('/notifications/unread-count')
}

export function markNotificationRead(id) {
  return request.put(`/notifications/${id}/read`)
}

export function markAllNotificationsRead() {
  return request.put('/notifications/read-all')
}
