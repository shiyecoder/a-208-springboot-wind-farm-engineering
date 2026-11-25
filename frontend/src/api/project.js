/** 项目管理API */
import request from '../utils/request'

/** 分页查询项目 */
export function getProjectPage(params) {
  return request.get('/api/project/page', { params })
}
/** 获取项目详情 */
export function getProjectById(id) {
  return request.get(`/api/project/${id}`)
}
/** 获取项目列表(下拉框) */
export function getProjectList() {
  return request.get('/api/project/list')
}
/** 新增项目 */
export function addProject(data) {
  return request.post('/api/project', data)
}
/** 更新项目 */
export function updateProject(data) {
  return request.put('/api/project', data)
}
/** 删除项目 */
export function deleteProject(id) {
  return request.delete(`/api/project/${id}`)
}
/** 获取项目成员 */
export function getProjectMembers(projectId) {
  return request.get(`/api/project/${projectId}/members`)
}
/** 添加项目成员 */
export function addProjectMember(projectId, data) {
  return request.post(`/api/project/${projectId}/members`, data)
}
/** 移除项目成员 */
export function removeProjectMember(projectId, userId) {
  return request.delete(`/api/project/${projectId}/members/${userId}`)
}
