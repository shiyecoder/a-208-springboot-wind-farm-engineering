/**
 * Token 本地存储管理工具
 */
const TOKEN_KEY = 'wind_power_token'
const USER_KEY = 'wind_power_user'

/** 获取Token */
export function getToken() {
  return localStorage.getItem(TOKEN_KEY)
}

/** 设置Token */
export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

/** 移除Token */
export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
}

/** 获取用户信息 */
export function getUserInfo() {
  const data = localStorage.getItem(USER_KEY)
  return data ? JSON.parse(data) : null
}

/** 保存用户信息 */
export function setUserInfo(user) {
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

/** 移除用户信息 */
export function removeUserInfo() {
  localStorage.removeItem(USER_KEY)
}

/** 清除所有登录信息 */
export function clearAuth() {
  removeToken()
  removeUserInfo()
}
