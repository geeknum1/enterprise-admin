import { defineStore } from 'pinia'
import { getInfo } from '@/api/auth'

/**
 * 递归查找第一个可见菜单的路由路径。
 * @param {object[]} menus 菜单树
 * @returns {string} 路由路径
 */
function findFirstPath(menus) {
  for (const menu of menus || []) {
    if (menu.visible !== 0 && menu.menuType === 'C' && menu.path) {
      return menu.path
    }
    const childPath = findFirstPath(menu.children)
    if (childPath) {
      return childPath
    }
  }
  return ''
}

/**
 * 权限与菜单状态。
 */
export const usePermissionStore = defineStore('permission', {
  state: () => ({
    /** 当前用户信息 */
    user: null,
    /** 角色列表 */
    roles: [],
    /** 权限标识列表 */
    permissions: [],
    /** 菜单树 */
    menus: [],
    /** 是否已加载用户信息与菜单 */
    loaded: false,
  }),
  getters: {
    /**
     * 第一个可访问的菜单路径，用于登录后默认跳转。
     * @returns {string} 路由路径
     */
    firstMenuPath(state) {
      return findFirstPath(state.menus) || '/dashboard'
    },
  },
  actions: {
    /**
     * 加载当前用户信息与菜单树。
     * @returns {Promise<object>} 后端返回的数据
     */
    async loadUserInfo() {
      const data = await getInfo()
      this.user = data.user
      this.roles = data.roles || []
      this.permissions = data.permissions || []
      this.menus = data.menus || []
      this.loaded = true
      return data
    },
    /**
     * 重置状态，退出登录或 token 失效时调用。
     */
    reset() {
      this.user = null
      this.roles = []
      this.permissions = []
      this.menus = []
      this.loaded = false
    },
  },
})
