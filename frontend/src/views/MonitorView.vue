<template>
  <div class="page">
    <h2>模型调用监控</h2>

    <el-card class="mb16">
      <el-form :inline="true" :model="filters">
        <el-form-item label="模型">
          <el-input v-model="filters.modelNames" placeholder="多个模型逗号分隔" style="width: 220px" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="filters.status" style="width: 140px">
            <el-option label="全部" value="all" />
            <el-option label="成功" value="success" />
            <el-option label="失败" value="failed" />
          </el-select>
        </el-form-item>
        <el-form-item label="Agent">
          <el-input v-model="filters.agentId" placeholder="agent id" style="width: 160px" />
        </el-form-item>
        <el-form-item label="关键词">
          <el-input v-model="filters.keyword" placeholder="requestId / error" style="width: 200px" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="search">查询</el-button>
          <el-button @click="reset">重置</el-button>
          <el-button type="success" @click="exportCsv">导出CSV</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-row :gutter="12" class="mb16">
      <el-col :span="6"><el-card>总调用：{{ overview.totalCalls || 0 }}</el-card></el-col>
      <el-col :span="6"><el-card>成功率：{{ overview.successRate || 0 }}%</el-card></el-col>
      <el-col :span="6"><el-card>平均耗时：{{ overview.avgLatencyMs || 0 }}ms</el-card></el-col>
      <el-col :span="6"><el-card>失败数：{{ overview.failedCalls || 0 }}</el-card></el-col>
    </el-row>

    <el-row :gutter="12" class="mb16">
      <el-col :span="12">
        <el-card>
          <template #header>调用趋势（分钟聚合）</template>
          <el-table :data="callTrend" size="small" max-height="280">
            <el-table-column prop="time" label="时间" min-width="160" />
            <el-table-column prop="count" label="调用量" width="100" />
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>耗时趋势（分钟聚合）</template>
          <el-table :data="latencyTrend" size="small" max-height="280">
            <el-table-column prop="time" label="时间" min-width="160" />
            <el-table-column prop="avgLatencyMs" label="平均耗时" width="120" />
            <el-table-column prop="p95LatencyMs" label="P95" width="120" />
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-card>
      <template #header>调用日志</template>
      <el-table :data="logs.records || []" border>
        <el-table-column prop="requestId" label="Request ID" min-width="180" show-overflow-tooltip />
        <el-table-column prop="provider" label="Provider" width="120" />
        <el-table-column prop="modelName" label="模型" width="160" />
        <el-table-column prop="agentId" label="Agent" width="120" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="latencyMs" label="耗时(ms)" width="120" />
        <el-table-column prop="startTime" label="时间" min-width="170" />
        <el-table-column prop="errorMessage" label="错误" min-width="200" show-overflow-tooltip />
      </el-table>
      <div class="pager">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :total="logs.total || 0"
          v-model:current-page="page.page"
          v-model:page-size="page.pageSize"
          :page-sizes="[20, 50, 100]"
          @change="loadLogs"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import {
  getMonitorOverview,
  getMonitorLogs,
  getCallCountTrend,
  getLatencyTrend,
  getMonitorExportUrl
} from '@/api/monitor'

const overview = reactive({})
const logs = reactive({ records: [], total: 0 })
const callTrend = ref([])
const latencyTrend = ref([])

const page = reactive({ page: 1, pageSize: 20 })
const filters = reactive({
  modelNames: '',
  status: 'all',
  agentId: '',
  keyword: ''
})

const buildParams = () => {
  const params = {
    page: page.page,
    pageSize: page.pageSize,
    status: filters.status,
    agentId: filters.agentId || undefined,
    keyword: filters.keyword || undefined
  }
  if (filters.modelNames) {
    params.modelNames = filters.modelNames
      .split(',')
      .map((x) => x.trim())
      .filter(Boolean)
  }
  return params
}

const loadOverview = async () => {
  const res = await getMonitorOverview(buildParams())
  Object.assign(overview, res.data.data || {})
}

const loadTrends = async () => {
  const params = buildParams()
  delete params.page
  delete params.pageSize
  const [a, b] = await Promise.all([
    getCallCountTrend(params),
    getLatencyTrend(params)
  ])
  callTrend.value = a.data.data || []
  latencyTrend.value = b.data.data || []
}

const loadLogs = async () => {
  const res = await getMonitorLogs(buildParams())
  Object.assign(logs, res.data.data || { records: [], total: 0 })
}

const search = async () => {
  page.page = 1
  await Promise.all([loadOverview(), loadTrends(), loadLogs()])
}

const reset = async () => {
  filters.modelNames = ''
  filters.status = 'all'
  filters.agentId = ''
  filters.keyword = ''
  await search()
}

const exportCsv = () => {
  const params = buildParams()
  delete params.page
  delete params.pageSize
  window.open(getMonitorExportUrl(params), '_blank')
  ElMessage.success('已开始导出')
}

onMounted(async () => {
  await Promise.all([loadOverview(), loadTrends(), loadLogs()])
})
</script>

<style scoped>
.page { display: flex; flex-direction: column; }
.mb16 { margin-bottom: 16px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
</style>
