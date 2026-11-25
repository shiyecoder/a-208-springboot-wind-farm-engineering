/** 个人中心API */
import request from '../utils/request'

/** 获取个人信息 */
export function getProfile() {
  return request.get('/api/profile/info')
}
/** 更新个人信息 */
export function updateProfile(data) {
  return request.put('/api/profile/info', data)
}
/** 修改密码 */
export function updatePassword(data) {
  return request.put('/api/profile/password', data)
}
/** 更新头像 */
export function updateAvatar(avatar) {
  return request.put('/api/profile/avatar', { avatar })
}
