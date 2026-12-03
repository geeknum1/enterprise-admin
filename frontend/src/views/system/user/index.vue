<script setup>
import { computed, nextTick, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus } from '@element-plus/icons-vue'
import {
  createUser,
  deleteUser,
  getDeptOptions,
  getUserDetail,
  getUserPage,
  getRoleOptions,
  resetUserPassword,
  updateUser,
  updateUserStatus,
} from '@/api/user'

const route = useRoute()
const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const deptOptions = ref([])
const roleOptions = ref([])

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  nickname: '',
  mobile: '',
  deptId: null,
  status: null,
})

const dialogVisible = ref(false)
const isEdit = ref(false)
const submitting = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  username: '',
  password: '',
  nickname: '',
  mobile: '',
  email: '',
  deptId: null,
  roleIds: [],
  remark: '',
})

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / query.pageSize)))
const createDateRange = ref([])

const formRules = computed(() => ({
  username: isEdit.value
    ? []
    : [
        { required: true, message: '请输入用户名', trigger: 'blur' },
        {
          pattern: /^[a-zA-Z0-9_]{4,20}$/,
          message: '用户名需为4~20位字母、数字或下划线',
          trigger: 'blur',
        },
      ],
  password: isEdit.value
    ? []
    : [
        { required: true, message: '请输入初始密码', trigger: 'blur' },
        {
          pattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,20}$/,
          message: '密码需为8~20位且同时包含字母和数字',
          trigger: 'blur',
        },
      ],
  nickname: [
    { required: true, message: '请输入姓名', trigger: 'blur' },
    { min: 2, max: 20, message: '姓名长度需为2~20个字符', trigger: 'blur' },
  ],
  mobile: [
    {
      pattern: /^$|^1[3-9]\d{9}$/,
      message: '手机号格式不正确',
      trigger: 'blur',
    },
  ],
  email: [
    {
      pattern: /^$|^[^\s@]+@[^\s@]+\.[^\s@]+$/,
      message: '邮箱格式不正确',
      trigger: 'blur',
    },
  ],
  remark: [{ max: 200, message: '备注长度不能超过200个字符', trigger: 'blur' }],
  deptId: [{ required: true, message: '请选择所属部门', trigger: 'change' }],
  roleIds: [
    {
      required: true,
      type: 'array',
      min: 1,
      message: '至少选择1个角色',
      trigger: 'change',
    },
  ],
}))

/**
 * 加载用户分页数据。
 */
async function loadList() {
  loading.value = true
  try {
    const data = await getUserPage({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      username: query.username || undefined,
      nickname: query.nickname || undefined,
      mobile: query.mobile || undefined,
      deptId: query.deptId || undefined,
      includeChildDept: query.deptId ? true : undefined,
      status: query.status,
      beginTime: createDateRange.value?.[0] ? `${createDateRange.value[0]} 00:00:00` : undefined,
      endTime: createDateRange.value?.[1] ? `${createDateRange.value[1]} 23:59:59` : undefined,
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
 * 加载部门、角色下拉选项。
 */
async function loadOptions() {
  try {
    const [depts, roles] = await Promise.all([getDeptOptions(), getRoleOptions()])
    deptOptions.value = depts || []
    roleOptions.value = roles || []
  } catch {
    // 错误提示由响应拦截器统一处理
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
  query.username = ''
  query.nickname = ''
  query.mobile = ''
  query.deptId = null
  query.status = null
  createDateRange.value = []
  query.pageNum = 1
  loadList()
}

/**
 * 重置表单数据。
 */
function resetForm() {
  form.id = null
  form.username = ''
  form.password = ''
  form.nickname = ''
  form.mobile = ''
  form.email = ''
  form.deptId = null
  form.roleIds = []
  form.remark = ''
}

/**
 * 打开新增抽屉。
 */
async function openCreate() {
  isEdit.value = false
  resetForm()
  await loadOptions()
  dialogVisible.value = true
  await nextTick()
  formRef.value?.clearValidate()
}

/**
 * 打开编辑抽屉并回填数据。
 * @param {object} row 用户行数据
 */
async function openEdit(row) {
  await loadOptions()
  try {
    const detail = await getUserDetail(row.id)
    isEdit.value = true
    form.id = detail.id
    form.username = detail.username
    form.password = ''
    form.nickname = detail.nickname
    form.mobile = detail.mobile
    form.email = detail.email
    form.deptId = detail.deptId
    form.roleIds = detail.roleIds || []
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
      await updateUser({
        id: form.id,
        nickname: form.nickname,
        mobile: form.mobile,
        email: form.email,
        deptId: form.deptId,
        roleIds: form.roleIds,
        remark: form.remark,
      })
      ElMessage.success('修改成功')
    } else {
      await createUser({
        username: form.username,
        password: form.password,
        nickname: form.nickname,
        mobile: form.mobile,
        email: form.email || null,
        deptId: form.deptId,
        roleIds: form.roleIds,
        remark: form.remark || null,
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
 * 重置密码。
 * @param {object} row 用户行数据
 */
async function handleResetPassword(row) {
  try {
    const result = await ElMessageBox.prompt(
      `请输入用户“${row.username}”的新密码（8~20位，需包含字母和数字）`,
      '重置密码',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputType: 'password',
        inputPattern: /^(?=.*[A-Za-z])(?=.*\d)[A-Za-z\d]{8,20}$/,
        inputErrorMessage: '密码需为8~20位且同时包含字母和数字',
      },
    )
    await resetUserPassword(row.id, result.value)
    ElMessage.success('密码重置成功')
  } catch {
    // 取消或请求失败
  }
}

/**
 * 删除用户，二次确认。
 * @param {object} row 用户行数据
 */
async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定要删除用户“${row.username}”吗？删除后不可恢复。`,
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
    await deleteUser(row.id)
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
 * @param {object} row 用户行数据
 * @returns {Promise<boolean>} 是否允许切换
 */
async function handleStatusChange(row) {
  if (isSuperAdmin(row)) {
    return false
  }
  const nextStatus = row.status === 1 ? 0 : 1
  try {
    await ElMessageBox.confirm(
      `确定要${nextStatus === 1 ? '启用' : '停用'}用户“${row.username}”吗？`,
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
    await updateUserStatus(row.id, nextStatus)
    ElMessage.success(nextStatus === 1 ? '已启用' : '已停用')
    await loadList()
    return true
  } catch {
    return false
  }
}

/**
 * 判断是否为内置超级管理员。
 * @param {object} row 用户行数据
 * @returns {boolean} 是否内置超管
 */
function isSuperAdmin(row) {
  return row.username === 'admin' || (row.roles || []).some((role) => role.roleCode === 'SUPER_ADMIN')
}

onMounted(async () => {
  loadList()
  await loadOptions()
  if (route.query.create === '1') {
    await openCreate()
    router.replace({ path: route.path, query: {} })
  }
})
</script>

<template>
  <div class="user-page">
    <section class="surface-card filter-card">
      <div class="filter-grid">
        <label class="field">
          <span class="field-label">用户名</span>
          <el-input
            v-model="query.username"
            placeholder="请输入用户名（模糊）"
            clearable
            @keyup.enter="handleSearch"
          />
        </label>
        <label class="field">
          <span class="field-label">姓名</span>
          <el-input
            v-model="query.nickname"
            placeholder="请输入姓名（模糊）"
            clearable
            @keyup.enter="handleSearch"
          />
        </label>
        <label class="field">
          <span class="field-label">手机号</span>
          <el-input
            v-model="query.mobile"
            placeholder="请输入手机号"
            clearable
            @keyup.enter="handleSearch"
          />
        </label>
        <label class="field">
          <span class="field-label">所属部门（含下级）</span>
          <el-select v-model="query.deptId" placeholder="全部部门" clearable>
            <el-option
              v-for="dept in deptOptions"
              :key="dept.id"
              :label="dept.deptName"
              :value="dept.id"
            />
          </el-select>
        </label>
        <label class="field date-field">
          <span class="field-label">创建时间</span>
          <el-date-picker
            v-model="createDateRange"
            type="daterange"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            value-format="YYYY-MM-DD"
            class="date-picker"
          />
        </label>
        <div class="filter-actions">
          <label class="field status-field">
            <span class="field-label">状态</span>
            <el-select v-model="query.status" placeholder="全部" clearable>
              <el-option label="启用" :value="1" />
              <el-option label="停用" :value="0" />
            </el-select>
          </label>
          <el-button type="primary" @click="handleSearch">查询</el-button>
          <el-button @click="handleReset">重置</el-button>
        </div>
      </div>
    </section>

    <section class="surface-card table-card">
      <div class="card-head">
        <div class="card-title-row">
          <h1 class="card-title">用户列表</h1>
          <span class="count-pill">共 {{ total }} 条</span>
        </div>
        <el-button type="primary" :icon="Plus" @click="openCreate">新增用户</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id" class="user-table">
        <el-table-column label="用户名" width="140">
          <template #default="{ row }">
            <span class="mono cell-username">{{ row.username }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="nickname" label="姓名" width="110">
          <template #default="{ row }">
            <span class="cell-name">{{ row.nickname }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="deptName" label="所属部门" width="120">
          <template #default="{ row }">{{ row.deptName || '-' }}</template>
        </el-table-column>
        <el-table-column label="手机号" width="140">
          <template #default="{ row }">
            <span class="mono cell-mobile">{{ row.mobile || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="角色" min-width="150">
          <template #default="{ row }">
            <span
              v-for="role in row.roles"
              :key="role.id"
              class="tag-pill role-tag"
              :class="{ 'is-primary': role.roleCode === 'SUPER_ADMIN' }"
            >
              {{ role.roleName }}
            </span>
            <span v-if="!row.roles || !row.roles.length">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="110">
          <template #default="{ row }">
            <button
              type="button"
              class="status-pill"
              :class="[
                row.status === 1 ? 'is-enabled' : 'is-disabled',
                { 'is-static': isSuperAdmin(row) },
              ]"
              :disabled="isSuperAdmin(row)"
              :aria-label="`切换用户 ${row.username} 的启用状态`"
              @click="handleStatusChange(row)"
            >
              <i class="dot"></i>
              {{ row.status === 1 ? '启用' : '停用' }}
            </button>
          </template>
        </el-table-column>
        <el-table-column label="最后登录时间" width="180">
          <template #default="{ row }">
            <span class="mono cell-time">{{ row.lastLoginTime || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="180">
          <template #default="{ row }">
            <span class="mono cell-time">{{ row.createTime || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" align="right">
          <template #default="{ row }">
            <span v-if="isSuperAdmin(row)" class="muted-hint">内置超管不可删停</span>
            <template v-else>
              <el-button link type="primary" size="small" @click="openEdit(row)">编辑</el-button>
              <el-button link class="gray-link" size="small" @click="handleResetPassword(row)">
                重置密码
              </el-button>
              <el-button link type="danger" size="small" @click="handleDelete(row)">删除</el-button>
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
        <h2 class="drawer-title">{{ isEdit ? '编辑用户' : '新增用户' }}</h2>
      </template>

      <div class="drawer-body">
        <el-form ref="formRef" :model="form" :rules="formRules" label-position="top">
          <el-form-item label="用户名" prop="username">
            <el-input
              v-model="form.username"
              placeholder="4~20 位字母、数字或下划线"
              :disabled="isEdit"
              maxlength="20"
            />
            <span class="field-hint">创建后不可修改，删除后不可复用</span>
          </el-form-item>
          <el-form-item label="姓名" prop="nickname">
            <el-input v-model="form.nickname" placeholder="2~20 个字符" maxlength="20" />
          </el-form-item>
          <el-form-item v-if="!isEdit" label="初始密码" prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="8~20 位，含字母和数字"
              show-password
              maxlength="20"
            />
          </el-form-item>
          <el-form-item label="所属部门" prop="deptId">
            <el-select v-model="form.deptId" placeholder="请选择启用状态的部门" class="full-width">
              <el-option
                v-for="dept in deptOptions"
                :key="dept.id"
                :label="dept.deptName"
                :value="dept.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="分配角色（至少 1 个）" prop="roleIds">
            <el-checkbox-group v-model="form.roleIds" class="role-options">
              <el-checkbox
                v-for="role in roleOptions"
                :key="role.id"
                :value="role.id"
                class="role-option"
              >
                {{ role.roleName }}
              </el-checkbox>
            </el-checkbox-group>
          </el-form-item>
          <el-form-item label="手机号" prop="mobile">
            <el-input
              v-model="form.mobile"
              placeholder="11 位手机号（列表将脱敏展示）"
              maxlength="11"
            />
          </el-form-item>
          <el-form-item label="邮箱" prop="email">
            <el-input
              v-model="form.email"
              placeholder="请输入邮箱（可选）"
              maxlength="100"
            />
          </el-form-item>
          <el-form-item label="备注" prop="remark">
            <el-input
              v-model="form.remark"
              type="textarea"
              :rows="2"
              placeholder="请输入备注（可选）"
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
            保存用户
          </el-button>
        </div>
      </template>
    </el-drawer>
  </div>
</template>

<style scoped>
.user-page {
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
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
  align-items: end;
}

.date-field {
  grid-column: span 2;
}

.date-picker {
  width: 100%;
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
  align-items: flex-end;
  gap: 10px;
  grid-column: span 2;
}

.status-field {
  flex: 1;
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

.user-table {
  width: 100%;
}

.cell-username {
  color: var(--ea-text);
  font-size: 13px;
}

.cell-name {
  color: var(--ea-text);
  font-weight: 500;
}

.cell-mobile,
.cell-time {
  color: var(--ea-text-secondary);
  font-size: 12px;
}

.role-tag {
  margin-right: 6px;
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

.field-hint {
  margin-top: 4px;
  color: var(--ea-text-secondary);
  font-size: 12px;
  line-height: 18px;
}

.full-width {
  width: 100%;
}

.role-options {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 8px;
  width: 100%;
}

.role-options :deep(.el-checkbox) {
  width: 100%;
  margin-right: 0;
  height: auto;
  padding: 10px 12px;
  border: 1px solid var(--ea-border);
  border-radius: 6px;
  background-color: var(--ea-surface-low);
}

.role-options :deep(.el-checkbox.is-checked) {
  border-color: var(--ea-primary);
  background-color: rgba(220, 225, 255, 0.3);
}

.role-options :deep(.el-checkbox__label) {
  color: var(--ea-text);
  font-size: 13px;
}

.drawer-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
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

  .date-field,
  .filter-actions {
    grid-column: span 1;
  }
}
</style>
