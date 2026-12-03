<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  createDept,
  deleteDept,
  getDeptTree,
  updateDept,
  updateDeptStatus,
} from '@/api/dept'

const ROOT_DEPT_ID = 1

const loading = ref(false)
const deptTree = ref([])
const expandedKeys = ref([])

const query = reactive({
  deptName: '',
  status: null,
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  parentId: 0,
  deptName: '',
  leader: '',
  phone: '',
  sort: 0,
  status: 1,
})

const totalDepts = computed(() => countNodes(deptTree.value))

const formRules = {
  deptName: [
    { required: true, message: '请输入部门名称', trigger: 'blur' },
    { max: 50, message: '部门名称长度不能超过50个字符', trigger: 'blur' },
  ],
  leader: [{ max: 20, message: '负责人长度不能超过20个字符', trigger: 'blur' }],
  phone: [
    {
      pattern: /^$|^[0-9-]{6,20}$/,
      message: '联系电话格式不正确',
      trigger: 'blur',
    },
  ],
}

/**
 * 统计部门节点数量。
 * @param {object[]} nodes 部门树
 * @returns {number} 节点数
 */
function countNodes(nodes) {
  return (nodes || []).reduce((total, node) => total + 1 + countNodes(node.children), 0)
}

/**
 * 收集默认展开的部门ID，仅展开前两级。
 * @param {object[]} nodes 部门树
 * @param {number} depth 当前层级
 * @param {Array<number>} keys 结果
 */
function collectExpandKeys(nodes, depth, keys) {
  if (depth > 2) {
    return
  }
  for (const node of nodes || []) {
    keys.push(node.id)
    collectExpandKeys(node.children, depth + 1, keys)
  }
}

/**
 * 构建上级部门选择树，排除当前部门子树。
 * @param {object[]} nodes 部门树
 * @param {number|null} excludeId 需要排除的部门ID
 * @returns {object[]} 上级部门选项
 */
function buildParentNodes(nodes, excludeId) {
  return (nodes || [])
    .filter((node) => node.id !== excludeId)
    .map((node) => ({
      ...node,
      children: buildParentNodes(node.children, excludeId),
    }))
}

const parentOptions = computed(() => [
  {
    id: 0,
    deptName: '顶级部门',
    disabled: !(isEdit.value && form.id === ROOT_DEPT_ID),
    children: buildParentNodes(deptTree.value, form.id),
  },
])

/**
 * 加载部门树。
 */
async function loadTree() {
  loading.value = true
  try {
    const data = await getDeptTree({
      deptName: query.deptName || undefined,
      status: query.status,
    })
    deptTree.value = data || []
    const keys = []
    collectExpandKeys(deptTree.value, 1, keys)
    expandedKeys.value = keys
  } catch {
    deptTree.value = []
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
  query.deptName = ''
  query.status = null
  loadTree()
}

/**
 * 重置表单。
 */
function resetForm() {
  form.id = null
  form.parentId = 0
  form.deptName = ''
  form.leader = ''
  form.phone = ''
  form.sort = 0
  form.status = 1
}

/**
 * 打开新增抽屉。
 * @param {object|null} parent 上级部门
 */
async function openCreate(parent = null) {
  isEdit.value = false
  resetForm()
  if (parent) {
    form.parentId = parent.id
  } else {
    form.parentId = deptTree.value[0]?.id ?? 0
  }
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
}

/**
 * 打开编辑抽屉并回填数据。
 * @param {object} row 部门行数据
 */
async function openEdit(row) {
  isEdit.value = true
  form.id = row.id
  form.parentId = row.parentId ?? 0
  form.deptName = row.deptName
  form.leader = row.leader || ''
  form.phone = row.phone || ''
  form.sort = row.sort ?? 0
  form.status = row.status ?? 1
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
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
    deptName: form.deptName,
    leader: form.leader || null,
    phone: form.phone || null,
    sort: form.sort,
    status: form.status,
  }
  try {
    if (isEdit.value) {
      await updateDept({ id: form.id, ...payload })
      ElMessage.success('修改成功')
    } else {
      await createDept(payload)
      ElMessage.success('新增成功')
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
 * @param {object} row 部门行数据
 * @returns {Promise<boolean>} 是否允许切换
 */
async function handleStatusChange(row) {
  const nextStatus = row.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(
      `确定要${nextStatus === 1 ? '启用' : '停用'}部门“${row.deptName}”吗？`,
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
    await updateDeptStatus(row.id, nextStatus)
    ElMessage.success(nextStatus === 1 ? '已启用' : '已停用')
    await loadTree()
    return true
  } catch {
    return false
  }
}

/**
 * 删除部门，二次确认。
 * @param {object} row 部门行数据
 */
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定要删除部门“${row.deptName}”吗？删除后不可恢复。`,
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
    await deleteDept(row.id)
    ElMessage.success('删除成功')
    loadTree()
  } catch {
    // 错误提示由响应拦截器统一处理
  }
}

/**
 * 判断部门是否允许删除。
 * @param {object} row 部门行数据
 * @returns {boolean} 是否允许删除
 */
function canDelete(row) {
  return row.id !== ROOT_DEPT_ID && !(row.children && row.children.length)
}

onMounted(loadTree)
</script>

<template>
  <div class="dept-page">
    <section class="surface-card filter-card">
      <div class="filter-grid">
        <label class="field">
          <span class="field-label">部门名称</span>
          <el-input
            v-model="query.deptName"
            placeholder="请输入部门名称"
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
          <h1 class="card-title">部门列表</h1>
          <span class="count-pill">共 {{ totalDepts }} 个部门</span>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate()">新增部门</el-button>
      </div>

      <el-table
        v-loading="loading"
        :data="deptTree"
        row-key="id"
        :expand-row-keys="expandedKeys"
        :tree-props="{ children: 'children' }"
        class="dept-table"
      >
        <el-table-column label="部门名称" min-width="220">
          <template #default="{ row }">
            <span class="dept-name">{{ row.deptName }}</span>
          </template>
        </el-table-column>
        <el-table-column label="负责人" width="130">
          <template #default="{ row }">{{ row.leader || '-' }}</template>
        </el-table-column>
        <el-table-column label="联系电话" width="150">
          <template #default="{ row }">
            <span class="mono">{{ row.phone || '-' }}</span>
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
              :class="row.status === 1 ? 'is-enabled' : 'is-disabled'"
              :aria-label="`切换部门 ${row.deptName} 的启用状态`"
              @click="handleStatusChange(row)"
            >
              <i class="dot"></i>
              {{ row.status === 1 ? '启用' : '停用' }}
            </button>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">
            <span class="mono cell-time">{{ row.createTime || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openCreate(row)">
              新增子部门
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
      :title="isEdit ? '编辑部门' : '新增部门'"
      width="560px"
      :close-on-click-modal="false"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="formRules"
        label-position="top"
        class="dept-form"
      >
        <el-form-item label="上级部门">
          <el-tree-select
            v-model="form.parentId"
            :data="parentOptions"
            :props="{ label: 'deptName', children: 'children' }"
            node-key="id"
            check-strictly
            default-expand-all
            :render-after-expand="false"
            placeholder="请选择上级部门"
            :disabled="isEdit && form.id === ROOT_DEPT_ID"
            class="full-width"
          />
        </el-form-item>
        <el-form-item label="部门名称" prop="deptName">
          <el-input v-model="form.deptName" placeholder="请输入部门名称" maxlength="50" />
        </el-form-item>
        <el-form-item label="负责人" prop="leader">
          <el-input v-model="form.leader" placeholder="请输入负责人" maxlength="20" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" maxlength="20" />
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
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="handleSubmit">
          保存部门
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.dept-page {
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

.dept-name {
  color: var(--ea-text);
  font-size: 14px;
  font-weight: 500;
}

.cell-time {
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

.dept-form :deep(.el-form-item) {
  margin-bottom: 18px;
}

.full-width {
  width: 100%;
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
