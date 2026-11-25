/**
 * Axios 请求封装
 * 统一处理请求/响应拦截、Token注入、错误处理
 */
import axios from 'axios'
import { ElMessage } from 'element-plus'
import { getToken, clearAuth } from './auth'
import router from '../router'

// 创建 Axios 实例
const request = axios.create({
  baseURL: '', // 使用 Vite 代理，不需要设置 baseURL
  timeout: 15000
})

/**
 * 将 Date 对象格式化为后端期望的字符串 yyyy-MM-dd HH:mm:ss
 * 后端 Jackson 配置为该格式，而 el-date-picker 默认返回 Date 对象
 * axios 默认会序列化为 ISO 格式（含 T 和 Z），导致后端反序列化失败
 */
function formatDateToString(date) {
  const pad = (n) => (n < 10 ? '0' + n : '' + n)
  const y = date.getFullYear()
  const M = pad(date.getMonth() + 1)
  const d = pad(date.getDate())
  const h = pad(date.getHours())
  const m = pad(date.getMinutes())
  const s = pad(date.getSeconds())
  return `${y}-${M}-${d} ${h}:${m}:${s}`
}

// 匹配纯日期字符串 yyyy-MM-dd
const DATE_ONLY_REGEX = /^\d{4}-\d{2}-\d{2}$/

/**
 * 递归遍历对象/数组，将其中所有 Date 实例和纯日期字符串
 * 转换为后端期望的 yyyy-MM-dd HH:mm:ss 格式
 * - Date 对象（未设 value-format 的 el-date-picker）
 * - "yyyy-MM-dd" 字符串（设了 value-format="YYYY-MM-DD" 的 el-date-picker）
 */
function normalizeDates(value) {
  if (value === null || value === undefined) return value
  if (value instanceof Date) return formatDateToString(value)
  if (typeof value === 'string' && DATE_ONLY_REGEX.test(value)) {
    return value + ' 00:00:00'
  }
  if (Array.isArray(value)) {
    for (let i = 0; i < value.length; i++) {
      value[i] = normalizeDates(value[i])
    }
    return value
  }
  if (typeof value === 'object') {
    // 跳过 FormData / Blob 等特殊对象
    if (value instanceof FormData || value instanceof Blob) return value
    for (const key of Object.keys(value)) {
      value[key] = normalizeDates(value[key])
    }
    return value
  }
  return value
}

// 请求拦截器 - 自动注入 Token，统一格式化时间参数
request.interceptors.request.use(
  config => {
    const token = getToken()
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    // 统一处理请求体和查询参数中的 Date 对象，避免后端反序列化失败
    if (config.data) config.data = normalizeDates(config.data)
    if (config.params) config.params = normalizeDates(config.params)
    return config
  },
  error => {
    return Promise.reject(error)
  }
)

// 响应拦截器 - 统一处理响应和错误
request.interceptors.response.use(
  response => {
    const res = response.data
    // 业务状态码不为200时，提示错误
    if (res.code !== 200) {
      ElMessage.error(res.message || '请求失败')
      // 401 未授权，清除登录信息并跳转登录页
      if (res.code === 401) {
        clearAuth()
        router.push('/login')
      }
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res
  },
  error => {
    // HTTP 错误处理
    if (error.response) {
      const status = error.response.status
      if (status === 401) {
        ElMessage.error('登录已过期，请重新登录')
        clearAuth()
        router.push('/login')
      } else if (status === 403) {
        ElMessage.error('没有操作权限')
      } else if (status === 500) {
        ElMessage.error('服务器内部错误')
      } else {
        ElMessage.error(`请求错误: ${status}`)
      }
    } else {
      ElMessage.error('网络连接失败')
    }
    return Promise.reject(error)
  }
)

export default request
