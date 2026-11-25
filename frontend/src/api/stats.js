/** 统计数据API */
import request from '../utils/request'

export function getDashboardStats() {
  return request.get('/api/stats/dashboard')
}
export function getProjectProgressStats() {
  return request.get('/api/stats/projectProgress')
}
export function getTaskStatusStats() {
  return request.get('/api/stats/taskStatus')
}
export function getIssueTypeStats() {
  return request.get('/api/stats/issueType')
}
export function getIssueSeverityStats() {
  return request.get('/api/stats/issueSeverity')
}
export function getMonthlyProgressStats() {
  return request.get('/api/stats/monthlyProgress')
}
export function getWorkerTaskStats() {
  return request.get('/api/stats/workerTask')
}
export function getMyTaskStatusStats() {
  return request.get('/api/stats/myTaskStatus')
}
export function getMyMonthlyProgressStats() {
  return request.get('/api/stats/myMonthlyProgress')
}
export function getMyIssueTypeStats() {
  return request.get('/api/stats/myIssueType')
}
