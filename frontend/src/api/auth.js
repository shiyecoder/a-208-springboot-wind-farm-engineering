/** 认证相关API */
import request from '../utils/request'

/** 登录 */
export function login(data) {
  return request.post('/api/auth/login', data)
}

/** 注册 */
export function register(data) {
  return request.post('/api/auth/register', data)
}

/** 获取当前用户信息 */
export function getUserInfo() {
  return request.get('/api/auth/info')
}

/** 获取当前用户菜单 */
export function getMenus() {
  return request.get('/api/menu/user')
}
