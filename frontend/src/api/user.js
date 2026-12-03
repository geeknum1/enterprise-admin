import request from '@/utils/request'

/**
 * 分页查询用户。
 * @param {object} params 查询参数
 * @returns {Promise<{ list: object[], total: number, pageNum: number, pageSize: number }>} 分页数据
 */
export function getUserPage(params) {
  return request.get('/user/page', { params })
}

/**
 * 查询用户详情。
 * @param {number|string} id 用户ID
 * @returns {Promise<object>} 用户详情
 */
export function getUserDetail(id) {
  return request.get(`/user/${id}`)
}

/**
 * 新增用户。
 * @param {object} data 用户数据
 * @returns {Promise<number|string>} 新用户ID
 */
export function createUser(data) {
  return request.post('/user', data)
}

/**
 * 修改用户。
 * @param {object} data 用户数据
 * @returns {Promise<void>}
 */
export function updateUser(data) {
  return request.put('/user', data)
}

/**
 * 删除用户。
 * @param {number|string} id 用户ID
 * @returns {Promise<void>}
 */
export function deleteUser(id) {
  return request.delete(`/user/${id}`)
}

/**
 * 启用或停用用户。
 * @param {number|string} id 用户ID
 * @param {number} status 状态：1-启用，0-停用
 * @returns {Promise<void>}
 */
export function updateUserStatus(id, status) {
  return request.put(`/user/${id}/status`, { status })
}

/**
 * 重置用户密码。
 * @param {number|string} id 用户ID
 * @param {string} password 新密码
 * @returns {Promise<void>}
 */
export function resetUserPassword(id, password) {
  return request.put(`/user/${id}/password`, { password })
}

/**
 * 查询部门下拉选项。
 * @returns {Promise<object[]>} 部门列表
 */
export function getDeptOptions() {
  return request.get('/user/options/depts')
}

/**
 * 查询角色下拉选项。
 * @returns {Promise<object[]>} 角色列表
 */
export function getRoleOptions() {
  return request.get('/user/options/roles')
}
