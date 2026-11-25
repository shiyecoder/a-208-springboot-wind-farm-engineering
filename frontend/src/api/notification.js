/** 通知API */
import request from '../utils/request'

/** 分页查询通知 */
export function getNotificationPage(params) {
  return request.get('/api/notification/page', { params })
}
/** 获取未读数量 */
export function getUnreadCount() {
  return request.get('/api/notification/unread')
}
/** 标记单条为已读 */
export function markAsRead(id) {
  return request.put(`/api/notification/read/${id}`)
}
/** 标记全部已读 */
export function markAllRead() {
  return request.put('/api/notification/readAll')
}
