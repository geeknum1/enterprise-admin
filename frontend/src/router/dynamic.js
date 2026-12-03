/**
 * 动态路由注册：根据 /auth/info 返回的菜单树注册页面路由。
 */

/** 所有视图组件，用于按菜单 component 路径匹配 */
const viewModules = import.meta.glob('../views/**/*.vue')

/** 已注册的动态路由名称 */
const addedRouteNames = new Set()

/**
 * 根据菜单树注册路由，重复调用会先清理旧路由。
 * @param {import('vue-router').Router} router 路由实例
 * @param {object[]} menus 菜单树
 */
export function registerDynamicRoutes(router, menus) {
  resetDynamicRoutes(router)
  const walk = (nodes) => {
    for (const node of nodes || []) {
      if (node.menuType === 'C' && node.path) {
        const key = node.component ? `../views/${node.component}.vue` : ''
        const component = viewModules[key] || (() => import('@/views/placeholder/index.vue'))
        const name = `menu-${node.id}`
        router.addRoute('layout', {
          path: node.path,
          name,
          component,
          meta: {
            title: node.menuName,
            icon: node.icon,
            hidden: node.visible === 0,
            permission: node.permissionCode,
          },
        })
        addedRouteNames.add(name)
      }
      if (node.children?.length) {
        walk(node.children)
      }
    }
  }
  walk(menus)
}

/**
 * 移除所有已注册的动态路由。
 * @param {import('vue-router').Router} router 路由实例
 */
export function resetDynamicRoutes(router) {
  for (const name of addedRouteNames) {
    if (router.hasRoute(name)) {
      router.removeRoute(name)
    }
  }
  addedRouteNames.clear()
}
