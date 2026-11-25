/** 系统管理API（用户、角色、菜单、日志） */
import request from '../utils/request'

// ========== 用户管理 ==========
/** 分页查询用户 */
export function getUserPage(params) {
  return request.get('/api/user/page', { params })
}
/** 获取用户详情 */
export function getUserById(id) {
  return request.get(`/api/user/${id}`)
}
/** 新增用户 */
export function addUser(data, roleId) {
  return request.post(`/api/user?roleId=${roleId}`, data)
}
/** 更新用户 */
export function updateUser(data, roleId) {
  return request.put(`/api/user?roleId=${roleId}`, data)
}
/** 更新用户状态 */
export function updateUserStatus(id, status) {
  return request.put('/api/user/status', null, { params: { id, status } })
}
/** 重置密码 */
export function resetPassword(id) {
  return request.put(`/api/user/resetPassword/${id}`)
}
/** 删除用户 */
export function deleteUser(id) {
  return request.delete(`/api/user/${id}`)
}
/** 获取用户列表(下拉框) */
export function getUserList(roleKey) {
  return request.get('/api/user/list', { params: { roleKey } })
}

// ========== 角色管理 ==========
/** 分页查询角色 */
export function getRolePage(params) {
  return request.get('/api/role/page', { params })
}
/** 获取所有角色(下拉框) */
export function getRoleList() {
  return request.get('/api/role/list')
}
/** 获取角色详情 */
export function getRoleById(id) {
  return request.get(`/api/role/${id}`)
}
/** 新增角色 */
export function addRole(data) {
  return request.post('/api/role', data)
}
/** 更新角色 */
export function updateRole(data) {
  return request.put('/api/role', data)
}
/** 删除角色 */
export function deleteRole(id) {
  return request.delete(`/api/role/${id}`)
}
/** 获取角色已分配的菜单ID */
export function getRoleMenuIds(roleId) {
  return request.get(`/api/role/${roleId}/menus`)
}
/** 为角色分配菜单 */
export function assignRoleMenus(roleId, menuIds) {
  return request.post(`/api/role/${roleId}/menus`, menuIds)
}

// ========== 菜单管理 ==========
/** 获取菜单树 */
export function getMenuTree() {
  return request.get('/api/menu/tree')
}
/** 获取菜单详情 */
export function getMenuById(id) {
  return request.get(`/api/menu/${id}`)
}
/** 新增菜单 */
export function addMenu(data) {
  return request.post('/api/menu', data)
}
/** 更新菜单 */
export function updateMenu(data) {
  return request.put('/api/menu', data)
}
/** 删除菜单 */
export function deleteMenu(id) {
  return request.delete(`/api/menu/${id}`)
}

// ========== 操作日志 ==========
/** 分页查询日志 */
export function getLogPage(params) {
  return request.get('/api/log/page', { params })
}
