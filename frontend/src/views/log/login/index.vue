<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { getLoginLogPage } from '@/api/log'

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

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const dateRange = ref(defaultRange())

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  username: '',
  ip: '',
  status: null,
})

const pageCount = computed(() => Math.max(1, Math.ceil(total.value / query.pageSize)))

/**
 * 加载登录日志分页数据。
 */
async function loadList() {
  loading.value = true
  try {
    const data = await getLoginLogPage({
      pageNum: query.pageNum,
      pageSize: query.pageSize,
      username: query.username || undefined,
      ip: query.ip || undefined,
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
  query.username = ''
  query.ip = ''
  query.status = null
  dateRange.value = defaultRange()
  query.pageNum = 1
  loadList()
}

onMounted(loadList)
</script>

<template>
  <div class="log-page">
    <section class="surface-card filter-card">
      <div class="filter-grid">
        <label class="field">
          <span class="field-label">用户名</span>
          <el-input
            v-model="query.username"
            placeholder="请输入用户名"
            clearable
            @keyup.enter="handleSearch"
          />
        </label>
        <label class="field">
          <span class="field-label">IP</span>
          <el-input
            v-model="query.ip"
            placeholder="请输入IP"
            clearable
            @keyup.enter="handleSearch"
          />
        </label>
        <label class="field">
          <span class="field-label">状态</span>
          <el-select v-model="query.status" placeholder="全部" clearable>
            <el-option label="成功" :value="1" />
            <el-option label="失败" :value="0" />
          </el-select>
        </label>
        <label class="field date-field">
          <span class="field-label">登录时间</span>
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
          <h1 class="card-title">登录日志</h1>
          <span class="count-pill">共 {{ total }} 条</span>
        </div>
      </div>

      <el-table v-loading="loading" :data="tableData" row-key="id" class="log-table">
        <el-table-column prop="username" label="用户名" width="150">
          <template #default="{ row }">
            <span class="mono">{{ row.username }}</span>
          </template>
        </el-table-column>
        <el-table-column label="IP" width="150">
          <template #default="{ row }">
            <span class="mono">{{ row.ip || '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="location" label="登录地点" width="150">
          <template #default="{ row }">{{ row.location || '-' }}</template>
        </el-table-column>
        <el-table-column prop="browser" label="浏览器" min-width="160">
          <template #default="{ row }">{{ row.browser || '-' }}</template>
        </el-table-column>
        <el-table-column prop="os" label="操作系统" min-width="140">
          <template #default="{ row }">{{ row.os || '-' }}</template>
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
        <el-table-column prop="message" label="提示消息" min-width="180">
          <template #default="{ row }">{{ row.message || '-' }}</template>
        </el-table-column>
        <el-table-column label="登录时间" width="180">
          <template #default="{ row }">
            <span class="mono cell-time">{{ row.loginTime || '-' }}</span>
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
  grid-column: span 2;
}

.date-picker {
  width: 100%;
}

.filter-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  grid-column: span 2;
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

@media (max-width: 1200px) {
  .filter-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .date-field,
  .filter-actions {
    grid-column: span 2;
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
