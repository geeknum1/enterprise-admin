import request from '@/utils/request'

/**
 * 分页查询操作日志。
 * @param {object} params 查询参数
 * @returns {Promise<{ list: object[], total: number }>} 分页数据
 */
export function getOperationLogPage(params) {
  return request.get('/logs/operations', { params })
}

/**
 * 查询操作日志详情。
 * @param {number|string} id 日志ID
 * @returns {Promise<object>} 日志详情
 */
export function getOperationLogDetail(id) {
  return request.get(`/logs/operations/${id}`)
}

/**
 * 按日期清理操作日志。
 * @param {string} beforeDate 清理该日期之前的日志，格式 YYYY-MM-DD
 * @returns {Promise<void>}
 */
export function cleanOperationLogs(beforeDate) {
  return request.delete('/logs/operations', { params: { beforeDate } })
}

/**
 * 分页查询登录日志。
 * @param {object} params 查询参数
 * @returns {Promise<{ list: object[], total: number }>} 分页数据
 */
export function getLoginLogPage(params) {
  return request.get('/logs/logins', { params })
}
