/** 进度管理API */
import request from '../utils/request'

/** 分页查询进度 */
export function getProgressPage(params) {
  return request.get('/api/progress/page', { params })
}
/** 获取我的进度 */
export function getMyProgress(params) {
  return request.get('/api/progress/my', { params })
}
/** 提交进度填报 */
export function submitProgress(data) {
  return request.post('/api/progress', data)
}
/** 审批进度 */
export function approveProgress(data) {
  return request.put('/api/progress/approve', null, { params: data })
}
