import { createRouter, createWebHistory } from 'vue-router'
import { getToken, removeToken } from '@/utils/auth'
import { usePermissionStore } from '@/stores/permission'
import { registerDynamicRoutes, resetDynamicRoutes } from './dynamic'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/index.vue'),
      meta: { title: '登录' },
    },
    {
      path: '/',
      name: 'layout',
      component: () => import('@/layout/index.vue'),
      children: [],
    },
    {
      path: '/403',
      name: 'forbidden',
      component: () => import('@/views/error/403.vue'),
      meta: { title: '无访问权限' },
    },
    {
      path: '/404',
      name: 'notFound',
      component: () => import('@/views/error/404.vue'),
      meta: { title: '页面不存在' },
    },
  ],
})

router.beforeEach(async (to) => {
  const token = getToken()
  const permissionStore = usePermissionStore()

  if (to.path === '/login') {
    if (token) {
      return { path: '/' }
    }
    permissionStore.reset()
    resetDynamicRoutes(router)
    return true
  }

  if (!token) {
    permissionStore.reset()
    resetDynamicRoutes(router)
    return { path: '/login' }
  }

  if (!permissionStore.loaded) {
    try {
      const data = await permissionStore.loadUserInfo()
      registerDynamicRoutes(router, data.menus)
    } catch {
      removeToken()
      permissionStore.reset()
      resetDynamicRoutes(router)
      return { path: '/login' }
    }
    return {
      path: to.path === '/' ? permissionStore.firstMenuPath : to.fullPath,
      replace: true,
    }
  }

  if (to.path === '/') {
    return { path: permissionStore.firstMenuPath }
  }

  if (router.resolve(to.fullPath).matched.length === 0) {
    return { path: '/404' }
  }
  return true
})

export default router
