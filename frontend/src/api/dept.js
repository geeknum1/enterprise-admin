import request from '@/utils/request'

/**
 * 查询部门树。
 * @param {object} params 查询条件
 * @returns {Promise<object[]>} 部门树
 */
export function getDeptTree(params) {
  return request.get('/dept/tree', { params })
}

/**
 * 新增部门。
 * @param {object} data 部门数据
 * @returns {Promise<number|string>} 新部门ID
 */
export function createDept(data) {
  return request.post('/dept', data)
}

/**
 * 修改部门。
 * @param {object} data 部门数据
 * @returns {Promise<void>}
 */
export function updateDept(data) {
  return request.put('/dept', data)
}

/**
 * 删除部门。
 * @param {number|string} id 部门ID
 * @returns {Promise<void>}
 */
export function deleteDept(id) {
  return request.delete(`/dept/${id}`)
}

/**
 * 启用或停用部门。
 * @param {number|string} id 部门ID
 * @param {number} status 状态：1-启用，0-停用
 * @returns {Promise<void>}
 */
export function updateDeptStatus(id, status) {
  return request.put(`/dept/${id}/status`, { status })
}
