/** 施工阶段API */
import request from '../utils/request'

/** 获取项目阶段列表 */
export function getStageList(projectId) {
  return request.get('/api/stage/list', { params: { projectId } })
}
/** 新增阶段 */
export function addStage(data) {
  return request.post('/api/stage', data)
}
/** 更新阶段 */
export function updateStage(data) {
  return request.put('/api/stage', data)
}
/** 删除阶段 */
export function deleteStage(id) {
  return request.delete(`/api/stage/${id}`)
}
/** 导入模板阶段 */
export function importTemplate(projectId) {
  return request.post(`/api/stage/import/${projectId}`)
}
/** 获取阶段模板列表 */
export function getStageTemplates() {
  return request.get('/api/stage/templates')
}
