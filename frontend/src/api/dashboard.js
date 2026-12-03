import request from '@/utils/request'

/**
 * 查询首页统计指标。
 * @returns {Promise<object>} 统计指标
 */
export function getDashboardStats() {
  return request.get('/dashboard/stats')
}
