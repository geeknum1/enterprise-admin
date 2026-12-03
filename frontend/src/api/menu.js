import request from '@/utils/request'

/**
 * 查询菜单树。
 * @param {object} params 查询条件
 * @returns {Promise<object[]>} 菜单树
 */
export function getMenuTree(params) {
  return request.get('/menu/tree', { params })
}

/**
 * 新增菜单。
 * @param {object} data 菜单数据
 * @returns {Promise<number|string>} 新菜单ID
 */
export function createMenu(data) {
  return request.post('/menu', data)
}

/**
 * 修改菜单。
 * @param {object} data 菜单数据
 * @returns {Promise<void>}
 */
export function updateMenu(data) {
  return request.put('/menu', data)
}

/**
 * 删除菜单。
 * @param {number|string} id 菜单ID
 * @returns {Promise<void>}
 */
export function deleteMenu(id) {
  return request.delete(`/menu/${id}`)
}

/**
 * 启用或停用菜单。
 * @param {number|string} id 菜单ID
 * @param {number} status 状态：1-启用，0-停用
 * @returns {Promise<void>}
 */
export function updateMenuStatus(id, status) {
  return request.put(`/menu/${id}/status`, { status })
}
