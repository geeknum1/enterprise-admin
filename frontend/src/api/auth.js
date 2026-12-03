import request from '@/utils/request'

/**
 * 账号密码登录。
 * @param {{ username: string, password: string }} data 登录参数
 * @returns {Promise<{ token: string, expiresIn: number, user: object }>} 登录结果
 */
export function login(data) {
  return request.post('/auth/login', data, { silentError: true })
}

/**
 * 获取当前登录用户信息、角色、权限与菜单树。
 * @returns {Promise<{ user: object, roles: object[], permissions: string[], menus: object[] }>} 用户信息
 */
export function getInfo() {
  return request.get('/auth/info')
}

/**
 * 修改当前登录用户密码。
 * @param {{ oldPassword: string, newPassword: string }} data 密码参数
 * @returns {Promise<void>}
 */
export function updatePassword(data) {
  return request.put('/auth/password', data)
}

/**
 * 退出登录，使服务端 token 失效。
 * @returns {Promise<void>}
 */
export function logout() {
  return request.post('/auth/logout')
}

