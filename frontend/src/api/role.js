import request from '@/utils/request'

/**
 * 分页查询角色。
 * @param {object} params 查询参数
 * @returns {Promise<{ list: object[], total: number }>} 分页数据
 */
export function getRolePage(params) {
  return request.get('/role/page', { params })
}

/**
 * 查询角色详情。
 * @param {number|string} id 角色ID
 * @returns {Promise<object>} 角色详情
 */
export function getRoleDetail(id) {
  return request.get(`/role/${id}`)
}

/**
 * 新增角色。
 * @param {object} data 角色数据
 * @returns {Promise<number|string>} 新角色ID
 */
export function createRole(data) {
  return request.post('/role', data)
}

/**
 * 修改角色。
 * @param {object} data 角色数据
 * @returns {Promise<void>}
 */
export function updateRole(data) {
  return request.put('/role', data)
}

/**
 * 删除角色。
 * @param {number|string} id 角色ID
 * @returns {Promise<void>}
 */
export function deleteRole(id) {
  return request.delete(`/role/${id}`)
}

/**
 * 启用或停用角色。
 * @param {number|string} id 角色ID
 * @param {number} status 状态：1-启用，0-停用
 * @returns {Promise<void>}
 */
export function updateRoleStatus(id, status) {
  return request.put(`/role/${id}/status`, { status })
}

/**
 * 查询角色已授权的菜单ID列表。
 * @param {number|string} id 角色ID
 * @returns {Promise<number[]>} 菜单ID列表
 */
export function getRoleMenuIds(id) {
  return request.get(`/role/${id}/menu-ids`)
}

/**
 * 查询菜单授权树。
 * @returns {Promise<object[]>} 菜单树
 */
export function getRoleMenuTree() {
  return request.get('/role/menus/tree')
}

/**
 * 保存角色菜单授权。
 * @param {number|string} id 角色ID
 * @param {number[]} menuIds 菜单ID列表
 * @returns {Promise<void>}
 */
export function assignRoleMenus(id, menuIds) {
  return request.put(`/role/${id}/menus`, { menuIds })
}
