<script setup>
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowDown, Expand, Fold, Management, SwitchButton, User } from '@element-plus/icons-vue'
import { usePermissionStore } from '@/stores/permission'
import { getUserInfo, removeToken } from '@/utils/auth'
import { logout } from '@/api/auth'
import { resetDynamicRoutes } from '@/router/dynamic'

const route = useRoute()
const router = useRouter()
const permissionStore = usePermissionStore()
const isCollapse = ref(false)
const storedUser = getUserInfo() || {}

const displayName = computed(
  () =>
    permissionStore.user?.nickname ||
    storedUser.nickname ||
    permissionStore.user?.username ||
    '管理员',
)
const avatarText = computed(() => (displayName.value || '管').slice(0, 1))
const roleCode = computed(
  () => permissionStore.roles?.[0]?.roleCode || storedUser.roles?.[0] || '—',
)
const roleName = computed(() => permissionStore.roles?.[0]?.roleName || '普通用户')

/**
 * 过滤隐藏菜单，并移除没有可见子项的目录。
 * @param {object[]} nodes 菜单树
 * @returns {object[]} 可见菜单树
 */
function filterMenus(nodes) {
  return (nodes || [])
    .filter((node) => node.visible !== 0)
    .map((node) => ({ ...node, children: filterMenus(node.children) }))
    .filter((node) => node.menuType !== 'M' || node.children.length > 0)
}

/**
 * 查找当前路由在菜单树中的名称链路。
 * @param {object[]} nodes 菜单树
 * @param {string} path 当前路径
 * @param {string[]} trail 已收集的名称
 * @returns {string[]|null} 名称链路
 */
function findTrail(nodes, path, trail = []) {
  for (const node of nodes || []) {
    if (node.menuType === 'C' && node.path === path) {
      return [...trail, node.menuName]
    }
    if (node.children?.length) {
      const nextTrail = node.menuType === 'M' ? [...trail, node.menuName] : trail
      const found = findTrail(node.children, path, nextTrail)
      if (found) {
        return found
      }
    }
  }
  return null
}

const visibleMenus = computed(() => filterMenus(permissionStore.menus))
const breadcrumbs = computed(
  () => findTrail(permissionStore.menus, route.path) || [route.meta.title || '首页'],
)

/**
 * 判断菜单是否处于激活状态。
 * @param {string} path 菜单路径
 * @returns {boolean} 是否激活
 */
function isActive(path) {
  return route.path === path
}

/**
 * 折叠/展开侧边栏。
 */
function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

/**
 * 处理顶部用户下拉菜单。
 * @param {string} command 指令
 */
async function handleCommand(command) {
  if (command === 'profile') {
    router.push('/profile')
    return
  }
  if (command === 'logout') {
    try {
      await logout()
    } catch {
      // 忽略退出接口异常，继续清理本地登录态
    }
    removeToken()
    permissionStore.reset()
    resetDynamicRoutes(router)
    ElMessage.success('已退出登录')
    router.replace('/login')
  }
}
</script>

<template>
  <a class="skip-link" href="#main-content">跳到主要内容</a>

  <div class="app-shell">
    <aside class="app-sidebar" :class="{ collapsed: isCollapse }">
      <div class="brand">
        <div class="brand-logo">
          <el-icon aria-hidden="true"><Management /></el-icon>
        </div>
        <span v-if="!isCollapse" class="brand-name">enterprise-admin</span>
      </div>

      <nav class="nav" aria-label="主导航">
        <template v-for="menu in visibleMenus" :key="menu.id">
          <router-link
            v-if="menu.menuType === 'C'"
            :to="menu.path"
            class="nav-item"
            :class="{ active: isActive(menu.path) }"
            :title="menu.menuName"
          >
            <el-icon class="nav-icon" aria-hidden="true">
              <component :is="menu.icon || 'Document'" />
            </el-icon>
            <span v-if="!isCollapse" class="nav-text">{{ menu.menuName }}</span>
          </router-link>

          <div v-else class="nav-group">
            <div v-if="!isCollapse" class="nav-group-label">{{ menu.menuName }}</div>
            <router-link
              v-for="child in menu.children"
              :key="child.id"
              :to="child.path"
              class="nav-item"
              :class="{ active: isActive(child.path) }"
              :title="child.menuName"
            >
              <el-icon class="nav-icon" aria-hidden="true">
                <component :is="child.icon || 'Document'" />
              </el-icon>
              <span v-if="!isCollapse" class="nav-text">{{ child.menuName }}</span>
            </router-link>
          </div>
        </template>
      </nav>

      <div class="sidebar-footer">
        <div class="role-chip" :title="`${roleName}（${roleCode}）`">
          {{ isCollapse ? roleCode.slice(0, 2) : roleCode }}
        </div>
      </div>
    </aside>

    <div class="app-body">
      <header class="app-header">
        <div class="header-left">
          <button type="button" class="icon-btn" aria-label="折叠或展开侧边栏" @click="toggleCollapse">
            <el-icon :size="20">
              <Expand v-if="isCollapse" />
              <Fold v-else />
            </el-icon>
          </button>
          <div class="breadcrumb">
            <template v-for="(name, index) in breadcrumbs" :key="name + index">
              <span v-if="index > 0" class="sep">/</span>
              <span :class="{ current: index === breadcrumbs.length - 1 }">{{ name }}</span>
            </template>
          </div>
        </div>

        <el-dropdown trigger="click" @command="handleCommand">
          <button type="button" class="user-trigger" aria-label="用户菜单">
            <span class="avatar">{{ avatarText }}</span>
            <span class="user-name">{{ displayName }}</span>
            <el-icon class="chevron" aria-hidden="true"><ArrowDown /></el-icon>
          </button>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="profile">
                <el-icon class="menu-icon"><User /></el-icon>
                个人中心
              </el-dropdown-item>
              <el-dropdown-item command="logout" divided>
                <el-icon class="menu-icon"><SwitchButton /></el-icon>
                退出登录
              </el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </header>

      <main id="main-content" class="app-main" tabindex="-1">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style scoped>
.skip-link {
  position: absolute;
  left: -9999px;
  top: 0;
  z-index: 10000;
  padding: 10px 16px;
  background-color: var(--ea-primary);
  color: #ffffff;
  font-size: 13px;
  text-decoration: none;
}

.skip-link:focus {
  left: 12px;
  top: 12px;
}

.app-shell {
  display: flex;
  height: 100%;
  min-height: 100vh;
  background-color: var(--ea-background);
}

.app-sidebar {
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
  width: 240px;
  background-color: #ffffff;
  border-right: 1px solid var(--ea-border);
  transition: width 0.2s ease;
  overflow: hidden;
}

.app-sidebar.collapsed {
  width: 64px;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
  height: 56px;
  padding: 0 16px;
  border-bottom: 1px solid var(--ea-border);
  flex-shrink: 0;
}

.brand-logo {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 6px;
  background-color: var(--ea-primary);
  color: var(--ea-on-primary);
  font-size: 18px;
  flex-shrink: 0;
}

.brand-name {
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 15px;
  font-weight: 600;
  color: var(--ea-text);
  white-space: nowrap;
}

.nav {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

.nav-group {
  margin-top: 20px;
}

.nav-group:first-child {
  margin-top: 0;
}

.nav-group-label {
  padding: 4px 12px;
  color: var(--ea-outline);
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.2px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 12px;
  margin-bottom: 2px;
  border-radius: 6px;
  color: var(--ea-text-secondary);
  font-size: 14px;
  font-weight: 500;
  text-decoration: none;
  white-space: nowrap;
  transition:
    background-color 0.1s ease,
    color 0.1s ease;
}

.nav-item:hover {
  background-color: var(--ea-background);
  color: var(--ea-text);
}

.nav-item.active {
  background-color: var(--ea-primary-container);
  color: var(--ea-on-primary-container);
}

.nav-icon {
  font-size: 20px;
  flex-shrink: 0;
}

.collapsed .nav-item {
  justify-content: center;
  padding: 8px 0;
}

.sidebar-footer {
  padding: 12px;
  border-top: 1px solid var(--ea-border);
  flex-shrink: 0;
}

.role-chip {
  padding: 8px 12px;
  border-radius: 6px;
  background-color: var(--ea-surface-low);
  color: var(--ea-outline);
  font-family: 'Red Hat Mono', Consolas, monospace;
  font-size: 12px;
  text-align: center;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.app-body {
  display: flex;
  flex-direction: column;
  flex: 1;
  min-width: 0;
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 60px;
  padding: 0 24px;
  background-color: #ffffff;
  border-bottom: 1px solid var(--ea-border);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.icon-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 6px;
  background-color: transparent;
  color: var(--ea-text-secondary);
  cursor: pointer;
}

.icon-btn:hover {
  background-color: var(--ea-background);
}

.breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--ea-text-secondary);
  min-width: 0;
}

.breadcrumb .sep {
  color: var(--ea-border-strong);
}

.breadcrumb .current {
  color: var(--ea-text);
  font-weight: 500;
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 6px 10px;
  border: none;
  border-radius: 6px;
  background-color: transparent;
  cursor: pointer;
}

.user-trigger:hover {
  background-color: var(--ea-background);
}

.avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background-color: var(--ea-primary);
  color: var(--ea-on-primary);
  font-size: 12px;
  font-weight: 500;
}

.user-name {
  font-size: 13px;
  color: var(--ea-text);
  white-space: nowrap;
}

.chevron {
  color: var(--ea-outline);
  font-size: 14px;
}

.menu-icon {
  margin-right: 8px;
}

.app-main {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
  background-color: var(--ea-background);
}

.app-main:focus {
  outline: none;
}

@media (max-width: 900px) {
  .app-main {
    padding: 16px;
  }

  .app-header {
    padding: 0 16px;
  }

  .user-name {
    display: none;
  }
}
</style>
