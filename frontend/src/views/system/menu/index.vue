<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  createMenu,
  deleteMenu,
  getMenuTree,
  updateMenu,
  updateMenuStatus,
} from '@/api/menu'

const CORE_MENU_IDS = [1, 2, 100, 200]

const ICON_OPTIONS = [
  'HomeFilled',
  'Setting',
  'User',
  'Avatar',
  'Menu',
  'OfficeBuilding',
  'Document',
  'Tickets',
  'Monitor',
  'Grid',
  'List',
  'Key',
  'Bell',
  'DataLine',
  'Folder',
  'Files',
]

const TYPE_LABEL = {
  M: '目录',
  C: '菜单',
  B: '按钮',
}

const loading = ref(false)
const menuTree = ref([])

const query = reactive({
  menuName: '',
  status: null,
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  parentId: 0,
  menuName: '',
  menuType: 'M',
  path: '',
  component: '',
  permissionCode: '',
  icon: '',
  sort: 0,
  visible: 1,
  status: 1,
})

const totalMenus = computed(() => countNodes(menuTree.value))

const allowedParentTypes = computed(() => (form.menuType === 'B' ? ['C'] : ['M']))

const formRules = computed(() => ({
  parentId: [
    {
      validator: (rule, value, callback) => {
        if (form.menuType === 'B' && !value) {
          callback(new Error('请选择所属菜单'))
          return
        }
        callback()
      },
      trigger: 'change',
    },
  ],
  menuName: [
    { required: true, message: '请输入菜单名称', trigger: 'blur' },
    { max: 50, message: '菜单名称长度不能超过50个字符', trigger: 'blur' },
  ],
  path: [
    {
      validator: (rule, value, callback) => {
        if ((form.menuType === 'M' || form.menuType === 'C') && !value) {
          callback(new Error('请输入路由路径'))
          return
        }
        callback()
      },
      trigger: 'blur',
    },
  ],
  component: [
    {
      validator: (rule, value, callback) => {
        if (form.menuType === 'C' && !value) {
          callback(new Error('请输入组件路径'))
          return
        }
        callback()
      },
      trigger: 'blur',
    },
  ],
  permissionCode: [
    {
      validator: (rule, value, callback) => {
        if (form.menuType === 'B' && !value) {
          callback(new Error('按钮的权限标识不能为空'))
          return
        }
        if (value && !/^[A-Za-z0-9:_-]+$/.test(value)) {
          callback(new Error('权限标识只能包含字母、数字、冒号、下划线或中划线'))
          return
        }
        callback()
      },
      trigger: 'blur',
    },
  ],
}))

/**
 * 统计菜单节点数量。
 * @param {object[]} nodes 菜单树
 * @returns {number} 节点数
 */
function countNodes(nodes) {
  return (nodes || []).reduce((total, node) => total + 1 + countNodes(node.children), 0)
}

/**
 * 构建上级菜单选择树，排除按钮与当前菜单子树。
 * @param {object[]} nodes 菜单树
 * @param {number|null} excludeId 需要排除的菜单ID
 * @returns {object[]} 上级菜单选项
 */
function buildParentNodes(nodes, excludeId) {
  return (nodes || [])
    .filter((node) => node.id !== excludeId)
    .map((node) => ({
      ...node,
      children: buildParentNodes(node.children, excludeId),
    }))
    .filter((node) => node.menuType !== 'B')
    .map((node) => ({
      ...node,
      disabled: !allowedParentTypes.value.includes(node.menuType),
    }))
}

const parentOptions = computed(() => [
  {
    id: 0,
    menuName: '顶级菜单',
    menuType: 'M',
    disabled: form.menuType === 'B',
    children: buildParentNodes(menuTree.value, form.id),
  },
])

/**
 * 加载菜单树。
 */
async function loadTree() {
  loading.value = true
  try {
    const data = await getMenuTree({
      menuName: query.menuName || undefined,
      status: query.status,
    })
    menuTree.value = data || []
  } catch {
    menuTree.value = []
  } finally {
    loading.value = false
  }
}

/**
 * 搜索。
 */
function handleSearch() {
  loadTree()
}

/**
 * 重置搜索条件。
 */
function handleReset() {
  query.menuName = ''
  query.status = null
  loadTree()
}

/**
 * 重置表单。
 */
function resetForm() {
  form.id = null
  form.parentId = 0
  form.menuName = ''
  form.menuType = 'M'
  form.path = ''
  form.component = ''
  form.permissionCode = ''
  form.icon = ''
  form.sort = 0
  form.visible = 1
  form.status = 1
}

/**
 * 打开新增抽屉。
 * @param {object|null} parent 上级菜单
 */
async function openCreate(parent = null) {
  isEdit.value = false
  resetForm()
  if (parent) {
    form.parentId = parent.id
    form.menuType = parent.menuType === 'M' ? 'C' : 'B'
  }
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
}

/**
 * 打开编辑抽屉并回填数据。
 * @param {object} row 菜单行数据
 */
async function openEdit(row) {
  isEdit.value = true
  form.id = row.id
  form.parentId = row.parentId ?? 0
  form.menuName = row.menuName
  form.menuType = row.menuType
  form.path = row.path || ''
  form.component = row.component || ''
  form.permissionCode = row.permissionCode || ''
  form.icon = row.icon || ''
  form.sort = row.sort ?? 0
  form.visible = row.visible ?? 1
  form.status = row.status ?? 1
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
}

/**
 * 菜单类型变化时重置上级与类型相关字段。
 */
function handleTypeChange() {
  form.parentId = form.menuType === 'B' ? null : 0
  formRef.value?.clearValidate(['parentId', 'path', 'component', 'permissionCode'])
}

/**
 * 提交新增或修改。
 */
async function handleSubmit() {
  if (!formRef.value) {
    return
  }
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) {
    return
  }
  submitting.value = true
  const payload = {
    parentId: form.parentId ?? 0,
    menuName: form.menuName,
    menuType: form.menuType,
    path: form.menuType === 'B' ? null : form.path || null,
    component: form.menuType === 'C' ? form.component || null : null,
    permissionCode: form.permissionCode || null,
    icon: form.icon || null,
    sort: form.sort,
    visible: form.menuType === 'B' ? 1 : form.visible,
    status: form.status,
  }
  try {
    if (isEdit.value) {
      await updateMenu({ id: form.id, ...payload })
      ElMessage.success('修改成功，刷新页面后菜单生效')
    } else {
      await createMenu(payload)
      ElMessage.success('新增成功，刷新页面后菜单生效')
    }
    dialogVisible.value = false
    loadTree()
  } catch {
    // 错误提示由响应拦截器统一处理
  } finally {
    submitting.value = false
  }
}

/**
 * 状态切换，二次确认后调用接口。
 * @param {object} row 菜单行数据
 * @returns {Promise<boolean>} 是否允许切换
 */
async function handleStatusChange(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(
      `确定要${nextStatus === 1 ? '启用' : '停用'}菜单“${row.menuName}”吗？`,
      '状态确认',
      {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消',
      },
    )
  } catch {
    return false
  }
  try {
    await updateMenuStatus(row.id, nextStatus)
    ElMessage.success(nextStatus === 1 ? '已启用' : '已停用')
    await loadTree()
    return true
  } catch {
    return false
  }
}

/**
 * 删除菜单，二次确认。
 * @param {object} row 菜单行数据
 */
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定要删除菜单“${row.menuName}”吗？删除后对应的角色授权将同步清理。`,
      '删除确认',
      {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消',
      },
    )
  } catch {
    return
  }
  try {
    await deleteMenu(row.id)
    ElMessage.success('删除成功')
    loadTree()
  } catch {
    // 错误提示由响应拦截器统一处理
  }
}

/**
 * 判断菜单是否允许删除。
 * @param {object} row 菜单行数据
 * @returns {boolean} 是否允许删除
 */
function canDelete(row) {
  return !CORE_MENU_IDS.includes(row.id) && !(row.children && row.children.length)
}

onMounted(loadTree)
</script>

<template>
  <div class="menu-page">
    <section class="surface-card filter-card">
      <div class="filter-grid">
        <label class="field">
          <span class="field-label">菜单名称</span>
          <el-input
            v-model="query.menuName"
            placeholder="请输入菜单名称"
            clearable
            @keyup.enter="handleSearch"
          />
        </label>
        <label class="field">
          <span class="field-label">状态</span>
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </label>
        <div class="filter-actions">
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>
    </section>

    <section class="surface-card table-card">
      <div class="card-head">
        <div class="card-title-row">
          <h1 class="card-title">菜单列表</h1>
          <span class="count-pill">共 {{ totalMenus }} 个菜单</span>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate()">新增菜单</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="menuTree"
        row-key="id"
        default-expand-all
        :tree-props="{ children: 'children' }"
        class="menu-table"
      >
        <el-table-column label="菜单名称" min-width="220">
          <template #default="{ row }">
            <div class="menu-name-cell">
              <el-icon v-if="row.icon" class="menu-icon">
                <component :is="row.icon" />
              </el-icon>
              <span class="menu-name">{{ row.menuName }}</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="类型" width="96">
          <template #default="{ row }">
            <span class="type-tag" :class="`type-${row.menuType.toLowerCase()}`">
              {{ TYPE_LABEL[row.menuType] }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="路由路径" min-width="150">
          <template #default="{ row }">
            <span class="mono path-text">{{ row.path || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="组件路径" min-width="170">
          <template #default="{ row }">
            <span class="mono path-text">{{ row.component || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="权限标识" min-width="180">
          <template #default="{ row }">
            <code v-if="row.permissionCode" class="code-chip">{{ row.permissionCode }}</code>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center">
          <template #default="{ row }">
            <span class="sort-value">{{ row.sort }}</span>
          </template>
        </el-table-column>
        <el-table-column label="显示" width="90">
          <template #default="{ row }">
            <span class="tag-pill" :class="{ 'is-primary': row.visible === 1 }">
              {{ row.visible === 1 ? '显示' : '隐藏' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <button
              type="button"
              class="status-pill"
              :class="row.status === 1 ? 'is-enabled' : 'is-disabled'"
              :aria-label="`切换菜单 ${row.menuName} 的启用状态`"
              @click="handleStatusChange(row)"
            >
              <i class="dot"></i>
              {{ row.status === 1 ? '启用' : '停用' }}
            </button>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="210" align="right">
          <template #default="{ row }">
            <el-button
              v-if="row.menuType !== 'B'"
              link
              type="primary"
              size="small"
              @click="openCreate(row)"
            >
              新增子菜单
            </el-button>
            <el-button link class="gray-link" size="small" @click="openEdit(row)">编辑</el-button>
            <el-button
              link
              type="danger"
              size="small"
              :disabled="!canDelete(row)"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </section>

    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑菜单' : '新增菜单'"
      width="600px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-position="top"
        class="menu-form"
      >
        <el-form-item label="上级菜单" prop="parentId">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            :props="{ label: 'menuName', children: 'children', disabled: 'disabled' }"
            node-key="id"
            check-strictly
            default-expand-all
            :render-after-expand="false"
            placeholder="请选择上级菜单"
            class="full-width"
          />
        </el-form-item>
        <el-form-item label="菜单类型" prop="menuType">
          <el-radio-group v-model="form.menuType" :disabled="isEdit" @change="handleTypeChange">
            <el-radio value="M">目录</el-radio>
            <el-radio value="C">菜单</el-radio>
            <el-radio value="B">按钮</el-radio>
          </el-radio-group>
          <span v-if="isEdit" class="field-hint">菜单类型创建后不可修改</span>
        </el-form-item>
        <el-form-item label="菜单名称" prop="menuName">
          <el-input v-model="form.menuName" placeholder="请输入菜单名称" maxlength="50" />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'B'" label="路由路径" prop="path">
          <el-input v-model="form.path" placeholder="如 /system/user" maxlength="200" />
        </el-form-item>
        <el-form-item v-if="form.menuType === 'C'" label="组件路径" prop="component">
          <el-input
            v-model="form.component"
            placeholder="如 system/user/index"
            maxlength="200"
          />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'M'" label="权限标识" prop="permissionCode">
          <el-input
            v-model="form.permissionCode"
            placeholder="如 system:user:create"
            maxlength="100"
          />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'B'" label="图标">
          <el-select v-model="form.icon" placeholder="请选择图标" clearable filterable class="full-width">
            <el-option v-for="icon in ICON_OPTIONS" :key="icon" :label="icon" :value="icon">
              <span class="icon-option">
                <el-icon><component :is="icon" /></el-icon>
                <span>{{ icon }}</span>
              </span>
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="排序" prop="sort">
          <el-input-number v-model="form.sort" :min="0" :max="9999" />
        </el-form-item>
        <el-form-item v-if="form.menuType !== 'B'" label="是否显示" prop="visible">
          <el-radio-group v-model="form.visible">
            <el-radio :value="1">显示</el-radio>
            <el-radio :value="0">隐藏</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">启用</el-radio>
            <el-radio :value="0">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          保存菜单
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.menu-page {
  display: flex;
  flex-direction: column;
  gap: 24px;
  max-width: 1440px;
}

.filter-card {
  padding: 20px;
}

.filter-grid {
  display: grid;
  grid-template-columns: 1fr 1fr 1.2fr;
  gap: 16px;
  align-items: end;
}

.field {
  display: flex;
  flex-direction: column;
  gap: 6px;
  min-width: 0;
}

.field-label {
  color: var(--ea-text);
  font-size: 12px;
  font-weight: 500;
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.table-card {
  overflow: hidden;
}

.card-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 24px;
  border-bottom: 1px solid var(--ea-border);
}

.card-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-title {
  margin: 0;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 18px;
  font-weight: 600;
}

.menu-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.menu-icon {
  color: var(--ea-text-secondary);
  font-size: 16px;
}

.menu-name {
  color: var(--ea-text);
  font-size: 14px;
  font-weight: 500;
}

.type-tag {
  display: inline-flex;
  align-items: center;
  padding: 2px 8px;
  border-radius: 9999px;
  font-size: 11px;
  font-weight: 500;
  white-space: nowrap;
}

.type-m {
  background-color: var(--ea-primary-container);
  color: var(--ea-on-primary-container);
}

.type-c {
  background-color: var(--ea-success-container);
  color: var(--ea-on-success-container);
}

.type-b {
  background-color: var(--ea-background);
  color: var(--ea-text-secondary);
}

.path-text {
  color: var(--ea-text-secondary);
  font-size: 12px;
}

.sort-value {
  color: var(--ea-text-secondary);
  font-size: 13px;
  font-variant-numeric: tabular-nums;
}

.gray-link {
  color: var(--ea-text-secondary);
}

.gray-link:hover {
  color: var(--ea-text);
}

.drawer-title {
  margin: 0;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 18px;
  font-weight: 600;
}

.menu-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.field-hint {
  margin-top: 4px;
  color: var(--ea-text-secondary);
  font-size: 12px;
  line-height: 18px;
}

.full-width {
  width: 100%;
}

.icon-option {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.drawer-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

@media (max-width: 900px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }
}
</style>
