import request from '@/utils/request'

export function getNotificationsByUserId(userId) {
  return request.get(`/notifications/user/${userId}`)
}

export function getUnreadNotifications(userId) {
  return request.get(`/notifications/user/${userId}/unread`)
}

export function getUnreadCount(userId) {
  return request.get(`/notifications/user/${userId}/count`)
}

export function markAsRead(id) {
  return request.put(`/notifications/${id}/read`)
}

export function markAllAsRead(userId) {
  return request.put(`/notifications/user/${userId}/read-all`)
}
