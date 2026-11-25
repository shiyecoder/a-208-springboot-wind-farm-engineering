/** 问题管理API */
import request from '../utils/request'

/** 分页查询问题 */
export function getIssuePage(params) {
  return request.get('/api/issue/page', { params })
}
/** 获取问题详情 */
export function getIssueById(id) {
  return request.get(`/api/issue/${id}`)
}
/** 新增问题 */
export function addIssue(data) {
  return request.post('/api/issue', data)
}
/** 更新问题 */
export function updateIssue(data) {
  return request.put('/api/issue', data)
}
/** 获取我上报的问题 */
export function getMyIssues(params) {
  return request.get('/api/issue/my', { params })
}
