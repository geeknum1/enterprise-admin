<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  assignRoleMenus,
  createRole,
  deleteRole,
  getRoleDetail,
  getRoleMenuIds,
  getRoleMenuTree,
  getRolePage,
  updateRole,
  updateRoleStatus,
} from '@/api/role'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  roleName: '',
  roleCode: '',
  status: null,
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  roleName: '',
  roleCode: '',
  sort: 0,
  status: 1,
  remark: '',
})

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / query.pageSize)))

const formRules = computed(() => ({
  roleName: [
    { required: true, message: '请输入角色名称', trigger: 'blur' },
    { min: 2, max: 20, message: '角色名称长度需为2~20个字符', trigger: 'blur' },
  ],
  roleCode: isEdit.value
    ? []
    : [
        { required: true, message: '请输入角色编码', trigger: 'blur' },
        {
          pattern: /^[A-Z0-9_]{2,50}$/,
          message: '角色编码需为2~50位大写字母、数字或下划线',
          trigger: 'blur',
        },
      ],
  sort: [{ required: true, message: '请输入排序值', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }],
}))

const assignVisible = ref(false)
const assignLoading = ref(false)
const assignSubmitting = ref(false)
const treeRef = ref(null)
const menuTreeData = ref([])
const assignRole = ref(null)

/**
 * 加载角色分页数据。
 */
async function loadList() {
  loading.value = true
  try {
    const data = await getRolePage({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      roleName: query.roleName || undefined,
      roleCode: query.roleCode || undefined,
      status: query.status,
    })
    tableData.value = data.list || []
    total.value = Number(data.total) || 0
  } catch {
    tableData.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

/**
 * 搜索。
 */
function handleSearch() {
  query.pageNum = 1
  loadList()
}

/**
 * 重置搜索条件。
 */
function handleReset() {
  query.roleName = ''
  query.roleCode = ''
  query.status = null
  query.pageNum = 1
  loadList()
}

/**
 * 重置表单。
 */
function resetForm() {
  form.id = null
  form.roleName = ''
  form.roleCode = ''
  form.sort = 0
  form.status = 1
  form.remark = ''
}

/**
 * 打开新增抽屉。
 */
async function openCreate() {
  isEdit.value = false
  resetForm()
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
}

/**
 * 打开编辑抽屉并回填数据。
 * @param {object} row 角色行数据
 */
async function openEdit(row) {
  try {
    const detail = await getRoleDetail(row.id)
    isEdit.value = true
    form.id = detail.id
    form.roleName = detail.roleName
    form.roleCode = detail.roleCode
    form.sort = detail.sort
    form.status = detail.status
    form.remark = detail.remark
    dialogVisible.value = true
    await nextTick()
    formRef.value?.clearValidate()
  } catch {
    // 错误提示由响应拦截器统一处理
  }
}

/**
 * 提交新增或编辑。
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
  try {
    if (isEdit.value) {
      await updateRole({
        id: form.id,
        roleName: form.roleName,
        sort: form.sort,
        status: form.status,
        remark: form.remark,
      })
      ElMessage.success('修改成功')
    } else {
      await createRole({
        roleName: form.roleName,
        roleCode: form.roleCode,
        sort: form.sort,
        status: form.status,
        remark: form.remark,
      })
      ElMessage.success('新增成功')
      query.pageNum = 1
    }
    dialogVisible.value = false
    loadList()
  } catch {
    // 错误提示由响应拦截器统一处理
  } finally {
    submitting.value = false
  }
}

/**
 * 删除角色，二次确认。
 * @param {object} row 角色行数据
 */
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定要删除角色“${row.roleName}”吗？删除后不可恢复。`,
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
    await deleteRole(row.id)
    ElMessage.success('删除成功')
    if (tableData.value.length === 1 && query.pageNum > 1) {
      query.pageNum -= 1
    }
    loadList()
  } catch {
    // 错误提示由响应拦截器统一处理
  }
}

/**
 * 状态切换，二次确认后调用接口。
 * @param {object} row 角色行数据
 * @returns {Promise<boolean>} 是否允许切换
 */
async function handleStatusChange(row) {
  if (isSuperAdminRole(row)) {
    return false
  }
  const nextStatus = row.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(
      `确定要${nextStatus === 1 ? '启用' : '停用'}角色“${row.roleName}”吗？`,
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
    await updateRoleStatus(row.id, nextStatus)
    ElMessage.success(nextStatus === 1 ? '已启用' : '已停用')
    await loadList()
    return true
  } catch {
    return false
  }
}

/**
 * 判断是否超级管理员角色。
 * @param {object} row 角色行数据
 * @returns {boolean} 是否超管角色
 */
function isSuperAdminRole(row) {
  return row.roleCode === 'SUPER_ADMIN'
}

/**
 * 收集菜单树中的叶子节点ID。
 * @param {object[]} nodes 菜单树
 * @param {Set<number>} leafIds 叶子ID集合
 */
function collectLeafIds(nodes, leafIds) {
  for (const node of nodes || []) {
    if (node.children?.length) {
      collectLeafIds(node.children, leafIds)
    } else {
      leafIds.add(node.id)
    }
  }
}

/**
 * 打开分配菜单权限抽屉。
 * @param {object} row 角色行数据
 */
async function openAssign(row) {
  assignRole.value = row
  assignVisible.value = true
  assignLoading.value = true
  try {
    const [tree, menuIds] = await Promise.all([getRoleMenuTree(), getRoleMenuIds(row.id)])
    menuTreeData.value = tree || []
    const leafIds = new Set()
    collectLeafIds(menuTreeData.value, leafIds)
    await nextTick()
    treeRef.value?.setCheckedKeys((menuIds || []).filter((id) => leafIds.has(id)))
  } catch {
    // 错误提示由响应拦截器统一处理
  } finally {
    assignLoading.value = false
  }
}

/**
 * 保存菜单授权。
 */
async function handleAssignSubmit() {
  if (!treeRef.value || !assignRole.value) {
    return
  }
  assignSubmitting.value = true
  try {
    const menuIds = treeRef.value.getCheckedKeys(true)
    await assignRoleMenus(assignRole.value.id, menuIds)
    ElMessage.success('权限保存成功')
    assignVisible.value = false
  } catch {
    // 错误提示由响应拦截器统一处理
  } finally {
    assignSubmitting.value = false
  }
}

/**
 * 授权抽屉关闭时清理数据。
 */
function handleAssignClosed() {
  menuTreeData.value = []
  assignRole.value = null
}

onMounted(loadList)
</script>

<template>
  <div class="role-page">
    <section class="surface-card filter-card">
      <div class="filter-grid">
        <label class="field">
          <span class="field-label">角色名称</span>
          <el-input
            v-model="query.roleName"
            placeholder="请输入角色名称"
            clearable
            @keyup.enter="handleSearch"
          />
        </label>
        <label class="field">
          <span class="field-label">角色编码</span>
          <el-input
            v-model="query.roleCode"
            placeholder="如 HR_SPECIALIST"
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
          <h1 class="card-title">角色列表</h1>
          <span class="count-pill">共 {{ total }} 个角色</span>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增角色</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id" class="role-table">
        <el-table-column label="角色名称" width="170">
          <template #default="{ row }">
            <div class="role-name-cell">
              <span class="role-name">{{ row.roleName }}</span>
              <span
                v-if="row.builtIn === 1"
                class="built-in-tag"
                :class="{ 'is-primary': row.roleCode === 'SUPER_ADMIN' }"
              >
                内置
              </span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="角色编码" width="170">
          <template #default="{ row }">
            <code
              class="code-chip"
              :class="{ 'is-primary': row.roleCode === 'SUPER_ADMIN' }"
            >
              {{ row.roleCode }}
            </code>
          </template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80" align="center">
          <template #default="{ row }">
            <span class="sort-value">{{ row.sort }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <button
              type="button"
              class="status-pill"
              :class="[
                row.status === 1 ? 'is-enabled' : 'is-disabled',
                { 'is-static': isSuperAdminRole(row) },
              ]"
              :disabled="isSuperAdminRole(row)"
              :aria-label="`切换角色 ${row.roleName} 的启用状态`"
              @click="handleStatusChange(row)"
            >
              <i class="dot"></i>
              {{ row.status === 1 ? '启用' : '停用' }}
            </button>
          </template>
        </el-table-column>
        <el-table-column prop="remark" label="备注" min-width="180">
          <template #default="{ row }">
            <span class="remark-text">{{ row.remark || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">
            <span class="mono cell-time">{{ row.createTime || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="250" align="right">
          <template #default="{ row }">
            <span v-if="isSuperAdminRole(row)" class="muted-hint">内置超管</span>
            <template v-else>
              <el-button link type="primary" size="small" @click="openAssign(row)">
                分配菜单权限
              </el-button>
              <el-button link class="gray-link" size="small" @click="openEdit(row)">编辑</el-button>
              <el-button
                v-if="row.builtIn !== 1"
                link
                type="danger"
                size="small"
                @click="handleDelete(row)"
              >
                删除
              </el-button>
            </template>
          </template>
        </el-table-column>
      </el-table>

      <div class="table-footer">
        <span class="page-info">
          第 {{ query.pageNum }} / {{ pageCount }} 页，每页 {{ query.pageSize }} 条
        </span>
        <el-pagination
          v-model:current-page="query.pageNum"
          :page-size="query.pageSize"
          :total="total"
          layout="prev, pager, next"
          @current-change="loadList"
        />
      </div>
    </section>

    <el-drawer
      v-model="dialogVisible"
      direction="rtl"
      :size="448"
      :close-on-click-modal="false"
      class="form-drawer"
    >
      <template #header>
        <h2 class="drawer-title">{{ isEdit ? '编辑角色' : '新增角色' }}</h2>
      </template>

      <div class="drawer-body">
        <el-form ref="formRef" :model="form" :rules="formRules" label-position="top">
          <el-form-item label="角色名称" prop="roleName">
            <el-input v-model="form.roleName" placeholder="请输入角色名称" maxlength="20" />
          </el-form-item>
          <el-form-item label="角色编码" prop="roleCode">
            <el-input
              v-model="form.roleCode"
              placeholder="如 HR_SPECIALIST，创建后不可修改"
              :disabled="isEdit"
              maxlength="50"
            />
          </el-form-item>
          <el-form-item label="排序" prop="sort">
            <el-input-number v-model="form.sort" :min="0" :max="9999" />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="form.status">
              <el-radio :value="1">启用</el-radio>
              <el-radio :value="0">停用</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input
              v-model="form.remark"
              type="textarea"
              :rows="3"
              placeholder="请输入备注"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <div class="drawer-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" :loading="submitting" @click="handleSubmit">
            保存角色
          </el-button>
        </div>
      </template>
    </el-drawer>

    <el-drawer
      v-model="assignVisible"
      direction="rtl"
      :size="512"
      :close-on-click-modal="false"
      class="assign-drawer"
      @closed="handleAssignClosed"
    >
      <template #header>
        <div class="assign-head">
          <h2 class="drawer-title">分配菜单权限</h2>
          <p class="assign-subtitle">
            {{ assignRole?.roleName }}（{{ assignRole?.roleCode }}）
          </p>
        </div>
      </template>

      <div v-loading="assignLoading" class="assign-body">
        <div class="assign-info">
          <span>
            父子联动：勾选目录或菜单将自动授权其下级按钮；保存后对该角色绑定的用户下一次请求生效。
          </span>
        </div>
        <div class="assign-tree">
          <el-tree
            ref="treeRef"
            :data="menuTreeData"
            :props="{ label: 'menuName', children: 'children' }"
            node-key="id"
            show-checkbox
            default-expand-all
            empty-text="暂无可分配菜单"
          >
            <template #default="{ data }">
              <span class="tree-node">
                <span class="tree-name" :class="{ strong: data.menuType !== 'B' }">
                  {{ data.menuName }}
                </span>
                <code v-if="data.permissionCode" class="tree-code">{{ data.permissionCode }}</code>
                <span v-if="data.menuType === 'M'" class="tree-type">目录 M</span>
              </span>
            </template>
          </el-tree>
        </div>
      </div>

      <template #footer>
        <div class="drawer-footer">
          <el-button @click="assignVisible = false">取消</el-button>
          <el-button type="primary" :loading="assignSubmitting" @click="handleAssignSubmit">
            保存权限配置
          </el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<style scoped>
.role-page {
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
  grid-template-columns: 1fr 1fr 1fr 1.1fr;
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

.role-name-cell {
  display: flex;
  align-items: center;
  gap: 8px;
}

.role-name {
  min-width: 0;
  overflow: hidden;
  color: var(--ea-text);
  font-size: 14px;
  font-weight: 500;
  white-space: nowrap;
  text-overflow: ellipsis;
}

.built-in-tag {
  display: inline-flex;
  align-items: center;
  padding: 1px 8px;
  border-radius: 9999px;
  background-color: var(--ea-background);
  color: var(--ea-text-secondary);
  font-size: 11px;
  font-weight: 500;
  white-space: nowrap;
  flex-shrink: 0;
}

.built-in-tag.is-primary {
  background-color: var(--ea-primary-container);
  color: var(--ea-on-primary-container);
}

.sort-value {
  color: var(--ea-text-secondary);
  font-size: 14px;
  font-variant-numeric: tabular-nums;
}

.remark-text {
  color: var(--ea-text-secondary);
  font-size: 13px;
}

.cell-time {
  color: var(--ea-text-secondary);
  font-size: 12px;
}

.muted-hint {
  color: var(--ea-outline);
  font-size: 12px;
}

.gray-link {
  color: var(--ea-text-secondary);
}

.gray-link:hover {
  color: var(--ea-text);
}

.table-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 24px;
  border-top: 1px solid var(--ea-border);
  background-color: var(--ea-surface-low);
}

.page-info {
  color: var(--ea-text-secondary);
  font-size: 13px;
  font-variant-numeric: tabular-nums;
}

.drawer-title {
  margin: 0;
  font-family: 'Wix Madefor Display', sans-serif;
  font-size: 18px;
  font-weight: 600;
}

.drawer-body {
  padding: 24px;
}

.drawer-body :deep(.el-form-item) {
  margin-bottom: 18px;
}

.drawer-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.assign-head {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.assign-subtitle {
  margin: 0;
  color: var(--ea-text-secondary);
  font-size: 13px;
}

.assign-body {
  padding: 24px;
}

.assign-info {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  margin-bottom: 16px;
  padding: 12px;
  border: 1px solid var(--ea-border);
  border-radius: 6px;
  background-color: var(--ea-surface-low);
  color: var(--ea-text-secondary);
  font-size: 13px;
  line-height: 20px;
}

.assign-tree {
  border: 1px solid var(--ea-border);
  border-radius: 6px;
  padding: 12px;
}

.tree-node {
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.tree-name {
  color: var(--ea-text-secondary);
  font-size: 13px;
}

.tree-name.strong {
  color: var(--ea-text);
  font-size: 14px;
  font-weight: 500;
}

.tree-code {
  color: var(--ea-outline);
  font-family: 'Red Hat Mono', Consolas, monospace;
  font-size: 11px;
}

.tree-type {
  padding: 1px 6px;
  border-radius: 4px;
  background-color: var(--ea-background);
  color: var(--ea-text-secondary);
  font-size: 11px;
}

.assign-tree :deep(.el-tree-node__content) {
  height: 34px;
  border-radius: 6px;
}

.assign-tree :deep(.el-tree-node__content:hover) {
  background-color: var(--ea-surface-low);
}

@media (max-width: 1200px) {
  .filter-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 768px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }
}
</style>
