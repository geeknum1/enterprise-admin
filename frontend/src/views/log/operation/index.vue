<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Delete } from '@element-plus/icons-vue'
import { usePermissionStore } from '@/stores/permission'
import {
  cleanOperationLogs,
  getOperationLogDetail,
  getOperationLogPage,
} from '@/api/log'

const OPERATION_TYPES = ['新增', '编辑', '删除', '启停', '授权', '重置密码', '清理']
const MODULE_OPTIONS = ['用户管理', '角色管理', '菜单管理', '部门管理', '操作日志']

/**
 * 格式化日期为 yyyy-MM-dd。
 * @param {Date} date 日期
 * @returns {string} 日期字符串
 */
function formatDate(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  return `${year}-${month}-${day}`
}

/**
 * 默认近 7 天时间范围。
 * @returns {string[]} 起止时间
 */
function defaultRange() {
  const end = new Date()
  const start = new Date()
  start.setDate(end.getDate() - 6)
  return [`${formatDate(start)} 00:00:00`, `${formatDate(end)} 23:59:59`]
}

const permissionStore = usePermissionStore()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dateRange = ref(defaultRange())

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  module: '',
  operationType: '',
  operatorName: '',
  status: null,
})

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / query.pageSize)))
const canClean = computed(
  () =>
    permissionStore.permissions.includes('*:*:*') ||
    permissionStore.permissions.includes('monitor:operation-log:clean'),
)

const detailVisible = ref(false)
const detailData = ref(null)

const cleanVisible = ref(false)
const cleanDate = ref('')
const cleanSubmitting = ref(false)

/**
 * 加载操作日志分页数据。
 */
async function loadList() {
  loading.value = true
  try {
    const data = await getOperationLogPage({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      module: query.module || undefined,
      operationType: query.operationType || undefined,
      operatorName: query.operatorName || undefined,
      status: query.status,
      beginTime: dateRange.value?.[0] || undefined,
      endTime: dateRange.value?.[1] || undefined,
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
  if (dateRange.value?.length === 2) {
    const start = new Date(dateRange.value[0].replace(/-/g, '/')).getTime()
    const end = new Date(dateRange.value[1].replace(/-/g, '/')).getTime()
    if (end - start > 90 * 24 * 3600 * 1000) {
      ElMessage.warning('查询时间跨度不能超过90天')
      return
    }
  }
  query.pageNum = 1
  loadList()
}

/**
 * 重置搜索条件。
 */
function handleReset() {
  query.module = ''
  query.operationType = ''
  query.operatorName = ''
  query.status = null
  dateRange.value = defaultRange()
  query.pageNum = 1
  loadList()
}

/**
 * 打开日志详情。
 * @param {object} row 日志行数据
 */
async function openDetail(row) {
  try {
    detailData.value = await getOperationLogDetail(row.id)
    detailVisible.value = true
  } catch {
    // 错误提示由响应拦截器统一处理
  }
}

/**
 * 格式化 JSON 参数。
 * @param {string} value 原始内容
 * @returns {string} 格式化后的内容
 */
function pretty(value) {
  if (!value) {
    return '-'
  }
  try {
    return JSON.stringify(JSON.parse(value), null, 2)
  } catch {
    return value
  }
}

/**
 * 打开清理弹窗。
 */
function openClean() {
  cleanDate.value = ''
  cleanVisible.value = true
}

/**
 * 执行日志清理。
 */
async function handleClean() {
  if (!cleanDate.value) {
    ElMessage.warning('请选择清理日期')
    return
  }
  try {
    await ElMessageBox.confirm(
      `确定要清理 ${cleanDate.value} 之前的操作日志吗？该操作不可恢复。`,
      '清理确认',
      {
        type: 'warning',
        confirmButtonText: '确定',
        cancelButtonText: '取消',
      },
    )
  } catch {
    return
  }
  cleanSubmitting.value = true
  try {
    await cleanOperationLogs(cleanDate.value)
    ElMessage.success('清理完成')
    cleanVisible.value = false
    query.pageNum = 1
    loadList()
  } catch {
    // 错误提示由响应拦截器统一处理
  } finally {
    cleanSubmitting.value = false
  }
}

onMounted(loadList)
</script>

<template>
  <div class="log-page">
    <section class="surface-card filter-card">
      <div class="filter-grid">
        <label class="field">
          <span class="field-label">操作人</span>
          <el-input
            v-model="query.operatorName"
            placeholder="请输入操作人"
            clearable
            @keyup.enter="handleSearch"
          />
        </label>
        <label class="field">
          <span class="field-label">操作模块</span>
          <el-select v-model="query.module" placeholder="全部" clearable>
            <el-option
              v-for="module in MODULE_OPTIONS"
              :key="module"
              :label="module"
              :value="module"
            />
          </el-select>
        </label>
        <label class="field">
          <span class="field-label">操作类型</span>
          <el-select v-model="query.operationType" placeholder="全部" clearable>
            <el-option
              v-for="type in OPERATION_TYPES"
              :key="type"
              :label="type"
              :value="type"
            />
          </el-select>
        </label>
        <label class="field">
          <span class="field-label">状态</span>
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </label>
        <label class="field date-field">
          <span class="field-label">操作时间</span>
          <el-date-picker
            v-model="dateRange"
            type="datetimerange"
            range-separator="至"
            start-placeholder="开始时间"
            end-placeholder="结束时间"
            value-format="YYYY-MM-DD HH:mm:ss"
            class="date-picker"
          />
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
          <h1 class="card-title">操作日志</h1>
          <span class="count-pill">共 {{ total }} 条</span>
        </div>
        <el-button v-if="canClean" :icon="Delete" @click="openClean">清理日志</el-button>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id" class="log-table">
        <el-table-column prop="module" label="操作模块" width="120" />
        <el-table-column prop="operationType" label="操作类型" width="100">
          <template #default="{ row }">
            <span class="tag-pill">{{ row.operationType }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="operatorName" label="操作人" width="120">
          <template #default="{ row }">{{ row.operatorName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="deptName" label="所属部门" width="120">
          <template #default="{ row }">{{ row.deptName || '-' }}</template>
        </el-table-column>
        <el-table-column prop="requestMethod" label="请求方式" width="100">
          <template #default="{ row }">
            <span class="mono method-text">{{ row.requestMethod || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="请求地址" min-width="200" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="mono url-text">{{ row.requestUrl || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="IP" width="130">
          <template #default="{ row }">
            <span class="mono">{{ row.ip || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <span
              class="status-pill is-static"
              :class="row.status === 1 ? 'is-enabled' : 'is-disabled'"
            >
              <i class="dot"></i>
              {{ row.status === 1 ? '成功' : '失败' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="耗时" width="90" align="right">
          <template #default="{ row }">
            <span class="mono">{{ row.costMs ?? 0 }} ms</span>
          </template>
        </el-table-column>
        <el-table-column label="操作时间" width="180">
          <template #default="{ row }">
            <span class="mono cell-time">{{ row.createTime || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="90" align="right" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" size="small" @click="openDetail(row)">
              详情
            </el-button>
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

    <el-dialog v-model="detailVisible" title="操作日志详情" width="680px">
      <div v-if="detailData" class="detail-grid">
        <div class="detail-row">
          <span class="detail-label">操作模块</span>
          <span>{{ detailData.module }} · {{ detailData.operationType }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">操作人</span>
          <span>{{ detailData.operatorName || '-' }}（{{ detailData.deptName || '-' }}）</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">请求信息</span>
          <span class="mono">{{ detailData.requestMethod }} {{ detailData.requestUrl }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">IP / 耗时</span>
          <span class="mono">{{ detailData.ip || '-' }} · {{ detailData.costMs ?? 0 }} ms</span>
        </div>
        <div class="detail-block">
          <span class="detail-label">请求参数</span>
          <pre class="detail-pre">{{ pretty(detailData.requestParam) }}</pre>
        </div>
        <div class="detail-block">
          <span class="detail-label">响应摘要</span>
          <pre class="detail-pre">{{ detailData.responseSummary || '-' }}</pre>
        </div>
        <div v-if="detailData.errorMsg" class="detail-block">
          <span class="detail-label">异常信息</span>
          <pre class="detail-pre error-text">{{ detailData.errorMsg }}</pre>
        </div>
        <div class="detail-block">
          <span class="detail-label">User-Agent</span>
          <pre class="detail-pre">{{ detailData.userAgent || '-' }}</pre>
        </div>
      </div>
    </el-dialog>

    <el-dialog v-model="cleanVisible" title="按日期清理日志" width="400px">
      <p class="clean-tip">将删除所选日期之前的全部操作日志，操作不可恢复。</p>
      <el-date-picker
        v-model="cleanDate"
        type="date"
        placeholder="请选择日期"
        value-format="YYYY-MM-DD"
        class="full-width"
      />
      <template #footer>
        <el-button @click="cleanVisible = false">取消</el-button>
        <el-button type="danger" :loading="cleanSubmitting" @click="handleClean">
          确定清理
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.log-page {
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

.date-field {
  grid-column: span 3;
}

.date-picker {
  width: 100%;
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

.method-text,
.url-text,
.cell-time {
  color: var(--ea-text-secondary);
  font-size: 12px;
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

.detail-grid {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-row {
  display: grid;
  grid-template-columns: 90px 1fr;
  gap: 12px;
  font-size: 13px;
  color: var(--ea-text);
}

.detail-label {
  color: var(--ea-text-secondary);
  font-size: 12px;
  font-weight: 500;
}

.detail-block {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-pre {
  margin: 0;
  padding: 12px;
  max-height: 180px;
  overflow: auto;
  border: 1px solid var(--ea-border);
  border-radius: 6px;
  background-color: var(--ea-surface-low);
  color: var(--ea-text);
  font-family: 'Red Hat Mono', Consolas, monospace;
  font-size: 12px;
  line-height: 18px;
  white-space: pre-wrap;
  word-break: break-all;
}

.error-text {
  color: var(--ea-error);
}

.clean-tip {
  margin: 0 0 16px;
  color: var(--ea-text-secondary);
  font-size: 13px;
}

.full-width {
  width: 100%;
}

@media (max-width: 1200px) {
  .filter-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .date-field {
    grid-column: span 2;
  }
}

@media (max-width: 768px) {
  .filter-grid {
    grid-template-columns: 1fr;
  }

  .date-field {
    grid-column: span 1;
  }
}
</style>
