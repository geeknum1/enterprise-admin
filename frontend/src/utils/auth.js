/** 本地存储的 token 键名 */
const TOKEN_KEY = 'token'

/** 本地存储的用户信息键名 */
const USER_INFO_KEY = 'userInfo'

/**
 * 读取 token。
 * @returns {string} token，不存在时返回空字符串
 */
export function getToken() {
  return localStorage.getItem(TOKEN_KEY) || ''
}

/**
 * 保存 token。
 * @param {string} token JWT token
 */
export function setToken(token) {
  localStorage.setItem(TOKEN_KEY, token)
}

/**
 * 清除 token 与用户信息。
 */
export function removeToken() {
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_INFO_KEY)
}

/**
 * 保存登录用户信息。
 * @param {object} user 用户信息
 */
export function setUserInfo(user) {
  localStorage.setItem(USER_INFO_KEY, JSON.stringify(user))
}

/**
 * 读取登录用户信息。
 * @returns {object|null} 用户信息
 */
export function getUserInfo() {
  const raw = localStorage.getItem(USER_INFO_KEY)
  if (!raw) {
    return null
  }
  try {
    return JSON.parse(raw)
  } catch {
    return null
  }
}
