/**
 * 全局日期时间格式化工具
 * 统一处理系统中所有时间格式
 */
import dayjs from 'dayjs'

/**
 * 格式化为日期 (YYYY-MM-DD)
 * @param {string|Date} value 日期值
 * @returns {string} 格式化结果
 */
export function formatDate(value) {
  if (!value) return ''
  return dayjs(value).format('YYYY-MM-DD')
}

/**
 * 格式化为日期时间 (YYYY-MM-DD HH:mm:ss)
 * @param {string|Date} value 日期时间值
 * @returns {string} 格式化结果
 */
export function formatDateTime(value) {
  if (!value) return ''
  return dayjs(value).format('YYYY-MM-DD HH:mm:ss')
}

/**
 * 格式化为短日期时间 (MM-DD HH:mm)
 * @param {string|Date} value 日期时间值
 * @returns {string} 格式化结果
 */
export function formatShortDateTime(value) {
  if (!value) return ''
  return dayjs(value).format('MM-DD HH:mm')
}

/**
 * 获取相对时间描述 (如: 3小时前)
 * @param {string|Date} value 日期时间值
 * @returns {string} 相对描述
 */
export function timeAgo(value) {
  if (!value) return ''
  const now = dayjs()
  const target = dayjs(value)
  const diffMinutes = now.diff(target, 'minute')
  if (diffMinutes < 1) return '刚刚'
  if (diffMinutes < 60) return `${diffMinutes}分钟前`
  const diffHours = now.diff(target, 'hour')
  if (diffHours < 24) return `${diffHours}小时前`
  const diffDays = now.diff(target, 'day')
  if (diffDays < 30) return `${diffDays}天前`
  return formatDate(value)
}
