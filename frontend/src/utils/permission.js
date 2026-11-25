/**
 * 前端权限控制工具
 */
import { useUserStore } from '@/store/user'

/** 判断当前用户是否拥有指定角色 */
export function hasRole(...roles) {
  const userStore = useUserStore()
  return roles.includes(userStore.userInfo?.roleKey)
}

export function isAdmin() { return hasRole('admin') }
export function isManager() { return hasRole('manager') }
export function isWorker() { return hasRole('worker') }

/** 获取当前角色key */
export function getRoleKey() {
  const userStore = useUserStore()
  return userStore.userInfo?.roleKey || ''
}
