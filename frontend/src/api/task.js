/** 任务管理API */
import request from '../utils/request'

/** 分页查询任务 */
export function getTaskPage(params) {
  return request.get('/api/task/page', { params })
}
/** 获取我的任务 */
export function getMyTasks(params) {
  return request.get('/api/task/my', { params })
}
/** 获取任务详情 */
export function getTaskById(id) {
  return request.get(`/api/task/${id}`)
}
/** 新增任务 */
export function addTask(data) {
  return request.post('/api/task', data)
}
/** 更新任务 */
export function updateTask(data) {
  return request.put('/api/task', data)
}
/** 删除任务 */
export function deleteTask(id) {
  return request.delete(`/api/task/${id}`)
}
