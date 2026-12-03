<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Avatar, CircleCheck, Key, Plus, User } from '@element-plus/icons-vue'
import { usePermissionStore } from '@/stores/permission'
import { getDashboardStats } from '@/api/dashboard'
import { getOperationLogPage } from '@/api/log'

const router = useRouter()
const permissionStore = usePermissionStore()

const stats = ref({
  userTotal: 0,
  enabledUsers: 0,
  roleTotal: 0,
  todayLoginCount: 0,
  todayLoginFailCount: 0,
})

const recentLogs = ref([])
const canViewLogs = computed(
  () =>
    permissionStore.permissions.includes('*:*:*') ||
    permissionStore.permissions.includes('monitor:operation-log:list'),
)

const greeting = computed(() => {
  const hour = new Date().getHours()
  if (hour < 6) {
    return '夜深了'
  }
  if (hour < 12) {
    return '早安'
  }
  if (hour < 18) {
    return '下午好'
  }
  return '晚上好'
})

const displayName = computed(
  () => permissionStore.user?.nickname || permissionStore.user?.username || '管理员',
)
const roleName = computed(() => permissionStore.roles?.[0]?.roleName || '普通用户')
const deptName = computed(() => permissionStore.user?.deptName || '-')
const enabledRate = computed(() => {
  if (!stats.value.userTotal) {
    return '0.0%'
  }
  return `${((stats.value.enabledUsers / stats.value.userTotal) * 100).toFixed(1)}%`
})

const QUICK_DESC = {
  '/system/user': '账号、部门与角色分配',
  '/system/role': '菜单与按钮权限树',
  '/system/dept': '5 级组织架构维护',
  '/system/menu': '目录、菜单与按钮维护',
  '/log/operation': '写操作审计与脱敏详情',
  '/log/login': '登录成功与失败记录',
}

const quickEntries = computed(() => {
  const result = []
  const walk = (nodes) => {
    for (const node of nodes || []) {
      if (node.menuType === 'C' && QUICK_DESC[node.path]) {
        result.push({
          path: node.path,
          name: node.menuName,
          icon: node.icon || 'Document',
          desc: QUICK_DESC[node.path],
        })
      }
      if (node.children?.length) {
        walk(node.children)
      }
    }
  }
  walk(permissionStore.menus)
  return result.slice(0, 4)
})

/**
 * 加载可统计的真实数据。
 */
async function loadStats() {
  try {
    const data = await getDashboardStats()
    stats.value = {
      userTotal: Number(data.userTotal) || 0,
      enabledUsers: Number(data.enabledUsers) || 0,
      roleTotal: Number(data.roleTotal) || 0,
      todayLoginCount: Number(data.todayLoginCount) || 0,
      todayLoginFailCount: Number(data.todayLoginFailCount) || 0,
    }
  } catch {
    // 错误提示由响应拦截器统一处理
  }
}

/**
 * 加载近期操作审计。
 */
async function loadRecentLogs() {
  if (!canViewLogs.value) {
    recentLogs.value = []
    return
  }
  try {
    const data = await getOperationLogPage({ pageNum: 1, pageSize: 5 })
    recentLogs.value = data.list || []
  } catch {
    recentLogs.value = []
  }
}

/**
 * 跳转到指定菜单。
 * @param {string} path 路由路径
 */
function go(path) {
  router.push(path)
}

/**
 * 跳转到用户管理并打开新增抽屉。
 */
function goCreateUser() {
  router.push({ path: '/system/user', query: { create: '1' } })
}

onMounted(() => {
  loadStats()
  loadRecentLogs()
})
</script>

<template>
  <div class="dashboard-page">
    <section class="surface-card welcome">
      <div>
        <div class="welcome-title-row">
          <h1 class="welcome-title">{{ greeting }}，{{ displayName }}</h1>
          <span class="tag-pill is-primary">{{ roleName }}</span>
        </div>
        <p class="welcome-sub">
          所属部门：<span class="strong">{{ deptName }}</span>
        </p>
      </div>
      <div class="welcome-actions">
        <el-button @click="go('/system/role')">管理角色权限</el-button>
        <el-button type="primary" :icon="Plus" @click="goCreateUser">新增用户</el-button>
      </div>
    </section>

    <section class="stats-grid">
      <div class="surface-card stat-card">
        <div class="stat-head">
          <span class="stat-label">用户总数</span>
          <el-icon class="stat-icon primary"><User /></el-icon>
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ stats.userTotal }}</span>
          <span class="stat-note">上限 500 人</span>
        </div>
      </div>

      <div class="surface-card stat-card">
        <div class="stat-head">
          <span class="stat-label">启用用户数</span>
          <el-icon class="stat-icon success"><CircleCheck /></el-icon>
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ stats.enabledUsers }}</span>
          <span class="stat-badge">{{ enabledRate }}</span>
        </div>
      </div>

      <div class="surface-card stat-card">
        <div class="stat-head">
          <span class="stat-label">角色数</span>
          <el-icon class="stat-icon primary"><Avatar /></el-icon>
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ stats.roleTotal }}</span>
          <span class="stat-note">可用角色</span>
        </div>
      </div>

      <div class="surface-card stat-card">
        <div class="stat-head">
          <span class="stat-label">今日登录次数</span>
          <el-icon class="stat-icon login"><Key /></el-icon>
        </div>
        <div class="stat-body">
          <span class="stat-value">{{ stats.todayLoginCount }}</span>
          <span class="stat-note error">{{ stats.todayLoginFailCount }} 次失败</span>
        </div>
      </div>
    </section>

    <section class="bottom-grid" :class="{ single: !canViewLogs }">
      <div class="surface-card quick-card">
        <div class="card-head">
          <h2 class="card-title">快捷入口</h2>
          <span class="card-hint">按已授权菜单生成</span>
        </div>
        <div class="quick-grid">
          <button
            v-for="entry in quickEntries"
            :key="entry.path"
            type="button"
            class="quick-item"
            @click="go(entry.path)"
          >
            <el-icon class="quick-icon"><component :is="entry.icon" /></el-icon>
            <span class="quick-name">{{ entry.name }}</span>
            <span class="quick-desc">{{ entry.desc }}</span>
          </button>
        </div>
      </div>

      <div v-if="canViewLogs" class="surface-card audit-card">
        <div class="audit-head">
          <h2 class="card-title">近期操作审计</h2>
          <el-button link type="primary" @click="go('/log/operation')">查看全部日志</el-button>
        </div>
        <div class="audit-table-wrap">
          <table class="audit-table">
            <thead>
              <tr>
                <th>操作模块</th>
                <th>操作人</th>
                <th>状态</th>
                <th class="align-right">操作时间</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="log in recentLogs" :key="log.id">
                <td>{{ log.module }} · {{ log.operationType }}</td>
                <td class="muted">{{ log.operatorName || '-' }}</td>
                <td>
                  <span
                    class="status-pill is-static"
                    :class="log.status === 1 ? 'is-enabled' : 'is-disabled'"
                  >
                    <i class="dot"></i>
                    {{ log.status === 1 ? '成功' : '失败' }}
                  </span>
                </td>
                <td class="align-right mono time">{{ log.createTime || '-' }}</td>
              </tr>
              <tr v-if="!recentLogs.length">
                <td colspan="4" class="empty">暂无操作记录</td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>
    </section>
  </div>
</template>

<style scoped>
.dashboard-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
  max-width: 1440px;
}

.welcome {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 24px;
}

.welcome-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.welcome-title {
  margin: 0;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 24px;
  line-height: 32px;
  font-weight: 600;
}

.welcome-sub {
  margin: 6px 0 0;
  color: var(--ea-text-secondary);
  font-size: 14px;
}

.welcome-sub .strong {
  color: var(--ea-text);
  font-weight: 500;
}

.welcome-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 24px;
}

.stat-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 20px;
}

.stat-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.stat-label {
  color: var(--ea-text-secondary);
  font-size: 12px;
  font-weight: 500;
}

.stat-icon {
  font-size: 20px;
}

.stat-icon.primary {
  color: var(--ea-primary);
}

.stat-icon.success {
  color: var(--ea-success);
}

.stat-icon.login {
  color: var(--ea-secondary, #3f6a00);
}

.stat-body {
  display: flex;
  align-items: baseline;
  justify-content: space-between;
}

.stat-value {
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 36px;
  line-height: 44px;
  font-weight: 700;
  font-variant-numeric: tabular-nums;
}

.stat-note {
  color: var(--ea-text-secondary);
  font-size: 13px;
}

.stat-note.error {
  color: var(--ea-error);
}

.stat-badge {
  padding: 2px 8px;
  border-radius: 9999px;
  background-color: var(--ea-success-container);
  color: var(--ea-on-success-container);
  font-size: 12px;
  font-weight: 500;
}

.bottom-grid {
  display: grid;
  grid-template-columns: 5fr 7fr;
  gap: 24px;
}

.bottom-grid.single {
  grid-template-columns: 1fr;
}

.quick-card {
  padding: 24px;
}

.audit-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.audit-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 24px;
  border-bottom: 1px solid var(--ea-border);
}

.audit-table-wrap {
  flex: 1;
  overflow-x: auto;
}

.audit-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.audit-table th {
  padding: 10px 20px;
  background-color: var(--ea-surface-low);
  border-bottom: 1px solid var(--ea-border);
  color: var(--ea-text-secondary);
  font-size: 12px;
  font-weight: 500;
}

.audit-table td {
  padding: 14px 20px;
  border-bottom: 1px solid var(--ea-border);
  color: var(--ea-text);
  font-size: 13px;
}

.audit-table tbody tr:hover td {
  background-color: var(--ea-surface-low);
}

.align-right {
  text-align: right;
}

.muted {
  color: var(--ea-text-secondary);
}

.time {
  color: var(--ea-text-secondary);
  font-size: 12px;
}

.empty {
  padding: 28px;
  text-align: center;
  color: var(--ea-text-secondary);
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.card-title {
  margin: 0;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 18px;
  font-weight: 600;
}

.card-hint {
  color: var(--ea-text-secondary);
  font-size: 13px;
}

.quick-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
}

.quick-item {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  padding: 16px;
  border: 1px solid var(--ea-border);
  border-radius: 6px;
  background-color: var(--ea-surface-low);
  text-align: left;
  cursor: pointer;
  transition:
    border-color 0.1s ease,
    background-color 0.1s ease;
}

.quick-item:hover {
  border-color: var(--ea-primary);
  background-color: rgba(220, 225, 255, 0.2);
}

.quick-icon {
  color: var(--ea-primary);
  font-size: 22px;
}

.quick-name {
  margin-top: 4px;
  color: var(--ea-text);
  font-size: 15px;
  font-weight: 600;
}

.quick-desc {
  color: var(--ea-text-secondary);
  font-size: 13px;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .quick-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .bottom-grid {
    grid-template-columns: 1fr;
  }
}

/* --------------------------------------------------------------------------
   编辑部式重构：平面分区、发丝分隔线、单一强调色
   -------------------------------------------------------------------------- */
.dashboard-page {
  gap: 0;
  max-width: 1320px;
}

.welcome {
  padding: 4px 0 30px;
  background-color: transparent;
  border: none;
  border-radius: 0;
  border-bottom: 1px solid var(--ea-border);
}

.welcome-title {
  font-size: 32px;
  line-height: 40px;
  letter-spacing: -0.8px;
}

.welcome-sub {
  margin-top: 10px;
  font-size: 13px;
}

.stats-grid {
  margin-top: 0;
  gap: 0;
  border-bottom: 1px solid var(--ea-border);
}

.stat-card {
  gap: 18px;
  padding: 24px 28px 28px;
  background-color: transparent;
  border: none;
  border-right: 1px solid var(--ea-border);
  border-radius: 0;
}

.stat-card:first-child {
  padding-left: 0;
}

.stat-card:last-child {
  border-right: none;
}

.stat-label {
  font-size: 10px;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.stat-value {
  font-size: 40px;
  line-height: 46px;
  letter-spacing: -1px;
}

.stat-badge {
  padding: 1px 8px;
  border-radius: 4px;
}

.bottom-grid {
  margin-top: 32px;
  padding-top: 28px;
  border-top: 1px solid var(--ea-border);
  gap: 48px;
}

.quick-card {
  padding: 0;
  background-color: transparent;
  border: none;
  border-radius: 0;
}

.card-head {
  margin-bottom: 8px;
}

.card-title {
  font-size: 16px;
  letter-spacing: -0.2px;
}

.card-hint {
  font-size: 11px;
  letter-spacing: 0.04em;
  text-transform: uppercase;
}

.quick-grid {
  gap: 0 40px;
}

.quick-item {
  gap: 3px;
  padding: 16px 0;
  background-color: transparent;
  border: none;
  border-bottom: 1px solid var(--ea-border);
  border-radius: 0;
  transition:
    color 0.15s ease,
    transform 0.15s ease;
}

.quick-item:hover {
  background-color: transparent;
  transform: translateX(2px);
}

.quick-item:hover .quick-name {
  color: var(--ea-primary);
}

.quick-icon {
  font-size: 18px;
}

.quick-name {
  margin-top: 6px;
  font-size: 14px;
  font-weight: 500;
}

.quick-desc {
  font-size: 12px;
}

.audit-card {
  background-color: transparent;
  border: none;
  border-radius: 0;
}

.audit-head {
  padding: 0 0 12px;
}

.audit-table th {
  padding: 10px 0;
  background-color: transparent;
  font-size: 10px;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.audit-table td {
  padding: 14px 0;
}

.audit-table tbody tr:hover td {
  background-color: transparent;
}

.audit-table .align-right {
  padding-left: 16px;
}

@media (max-width: 1200px) {
  .stat-card {
    border-right: none;
    border-bottom: 1px solid var(--ea-border);
    padding-left: 0;
  }

  .bottom-grid {
    gap: 32px;
  }
}
</style>

<style scoped>
/* Editorial Ink 重构 */
.welcome {
  padding: 0 0 32px;
  border-bottom: 2px solid var(--ea-text);
}

.welcome-eyebrow {
  margin: 0 0 14px;
  color: var(--ea-primary);
  font-family: 'IBM Plex Mono', Consolas, monospace;
  font-size: 9px;
  font-weight: 500;
  letter-spacing: 0.22em;
  text-transform: uppercase;
}

.welcome-title {
  font-family: 'Fraunces', Georgia, serif;
  font-size: 42px;
  line-height: 1.08;
  font-weight: 600;
  letter-spacing: -1.3px;
}

.welcome-sub {
  margin-top: 12px;
  color: var(--ea-text-secondary);
  font-size: 12px;
}

.stats-grid {
  margin-top: 0;
  border-top: 2px solid var(--ea-text);
  border-bottom: 1px solid var(--ea-border-strong);
}

.stat-card {
  padding: 26px 28px 30px;
  border-right: 1px solid var(--ea-border);
}

.stat-card:first-child {
  padding-left: 0;
}

.stat-label {
  font-family: 'IBM Plex Mono', Consolas, monospace;
  font-size: 9px;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: var(--ea-outline);
}

.stat-value {
  font-family: 'Fraunces', Georgia, serif;
  font-size: 48px;
  line-height: 1;
  font-weight: 600;
  letter-spacing: -1.6px;
}

.stat-badge {
  border-radius: 2px;
  font-family: 'IBM Plex Mono', Consolas, monospace;
  font-size: 10px;
  letter-spacing: 0.04em;
}

.bottom-grid {
  margin-top: 40px;
  padding-top: 0;
  border-top: none;
  gap: 48px;
}

.card-head {
  margin-bottom: 10px;
  padding-bottom: 12px;
  border-bottom: 1px solid var(--ea-border-strong);
}

.card-title {
  font-family: 'Fraunces', Georgia, serif;
  font-size: 20px;
  font-weight: 600;
  letter-spacing: -0.03em;
}

.card-hint {
  font-family: 'IBM Plex Mono', Consolas, monospace;
  font-size: 9px;
  letter-spacing: 0.1em;
}

.quick-grid {
  counter-reset: quickitem;
  gap: 0;
  grid-template-columns: 1fr;
}

.quick-item {
  counter-increment: quickitem;
  position: relative;
  gap: 2px;
  padding: 16px 0 16px 34px;
  border-bottom: 1px solid var(--ea-border);
  border-radius: 0;
  background-color: transparent;
  transition:
    color 0.15s ease,
    padding-left 0.15s ease;
}

.quick-item::before {
  content: '0' counter(quickitem);
  position: absolute;
  left: 0;
  top: 19px;
  color: var(--ea-primary);
  font-family: 'IBM Plex Mono', Consolas, monospace;
  font-size: 10px;
  letter-spacing: 0.04em;
}

.quick-item:hover {
  background-color: transparent;
  padding-left: 38px;
}

.quick-icon {
  display: none;
}

.quick-name {
  margin-top: 0;
  font-family: 'Fraunces', Georgia, serif;
  font-size: 16px;
  font-weight: 600;
  letter-spacing: -0.02em;
}

.quick-desc {
  font-size: 12px;
  color: var(--ea-text-secondary);
}

.audit-card {
  border: none;
  border-radius: 0;
  background-color: transparent;
}

.audit-head {
  padding: 0 0 12px;
  border-bottom: 1px solid var(--ea-border-strong);
}

.audit-table th {
  border-top: 2px solid var(--ea-text);
  border-bottom: 1px solid var(--ea-border-strong);
  padding: 11px 0;
  font-family: 'IBM Plex Mono', Consolas, monospace;
  font-size: 9px;
  letter-spacing: 0.12em;
}

.audit-table td {
  padding: 14px 0;
  border-bottom: 1px solid var(--ea-border);
}

.audit-table tbody tr:hover td {
  background-color: rgba(198, 59, 34, 0.03);
}

@media (max-width: 1200px) {
  .stat-card {
    border-right: none;
    border-bottom: 1px solid var(--ea-border);
    padding-left: 0;
  }
}
</style>

<style scoped>
/* 方案 2：恢复原型卡片风格 */
.dashboard-page {
  gap: 24px;
  max-width: 1440px;
}

.welcome {
  padding: 24px;
  background-color: var(--ea-surface);
  border: 1px solid var(--ea-border);
  border-radius: var(--ea-radius);
}

.welcome-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.welcome-title {
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 24px;
  line-height: 32px;
  letter-spacing: 0;
}

.welcome-sub {
  margin: 6px 0 0;
  color: var(--ea-text-secondary);
  font-size: 14px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 24px;
  margin: 0;
  border: none;
}

.stat-card {
  display: flex;
  flex-direction: column;
  gap: 12px;
  padding: 20px;
  background-color: var(--ea-surface);
  border: 1px solid var(--ea-border);
  border-radius: var(--ea-radius);
}

.stat-card:first-child {
  padding-left: 20px;
}

.stat-card:last-child {
  border-right: 1px solid var(--ea-border);
}

.stat-label {
  font-family: inherit;
  font-size: 12px;
  font-weight: 500;
  letter-spacing: 0;
  text-transform: none;
  color: var(--ea-text-secondary);
}

.stat-value {
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 36px;
  line-height: 44px;
  font-weight: 700;
  letter-spacing: 0;
  font-variant-numeric: tabular-nums;
}

.stat-badge {
  padding: 2px 8px;
  border-radius: 9999px;
  font-family: inherit;
  font-size: 12px;
  letter-spacing: 0;
}

.bottom-grid {
  display: grid;
  grid-template-columns: 5fr 7fr;
  gap: 24px;
  margin-top: 0;
  padding-top: 0;
  border-top: none;
}

.quick-card {
  padding: 24px;
  background-color: var(--ea-surface);
  border: 1px solid var(--ea-border);
  border-radius: var(--ea-radius);
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding-bottom: 0;
  border-bottom: none;
}

.card-title {
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 18px;
  font-weight: 600;
  letter-spacing: 0;
}

.card-hint {
  color: var(--ea-text-secondary);
  font-family: inherit;
  font-size: 13px;
  letter-spacing: 0;
  text-transform: none;
}

.quick-grid {
  counter-reset: none;
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.quick-item {
  position: static;
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 4px;
  padding: 16px;
  background-color: var(--ea-surface-low);
  border: 1px solid var(--ea-border);
  border-radius: 6px;
  transition:
    border-color 0.1s ease,
    background-color 0.1s ease;
}

.quick-item::before {
  display: none;
  content: none;
}

.quick-item:hover {
  padding-left: 16px;
  border-color: var(--ea-primary);
  background-color: rgba(220, 225, 255, 0.2);
}

.quick-icon {
  display: inline-flex;
  color: var(--ea-primary);
  font-size: 22px;
}

.quick-name {
  margin-top: 4px;
  font-family: inherit;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0;
}

.quick-desc {
  color: var(--ea-text-secondary);
  font-size: 13px;
}

.audit-card {
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background-color: var(--ea-surface);
  border: 1px solid var(--ea-border);
  border-radius: var(--ea-radius);
}

.audit-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 24px;
  border-bottom: 1px solid var(--ea-border);
}

.audit-table-wrap {
  flex: 1;
  overflow-x: auto;
}

.audit-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}

.audit-table th {
  padding: 10px 20px;
  background-color: var(--ea-surface-low);
  border-top: none;
  border-bottom: 1px solid var(--ea-border);
  color: var(--ea-text-secondary);
  font-family: inherit;
  font-size: 12px;
  font-weight: 500;
  letter-spacing: 0;
  text-transform: none;
}

.audit-table td {
  padding: 14px 20px;
  border-bottom: 1px solid var(--ea-border);
  color: var(--ea-text);
  font-size: 13px;
}

.audit-table tbody tr:hover td {
  background-color: var(--ea-surface-low);
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .stat-card {
    border-right: 1px solid var(--ea-border);
    border-bottom: 1px solid var(--ea-border);
    padding-left: 20px;
  }

  .bottom-grid {
    grid-template-columns: 1fr;
  }
}
</style>
