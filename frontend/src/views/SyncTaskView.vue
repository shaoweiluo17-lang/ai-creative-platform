<template>
  <div>
    <h2>同步任务</h2>
    <el-card class="mb16">
      <el-form :inline="true" :model="form">
        <el-form-item label="来源">
          <el-select v-model="form.source" style="width: 180px">
            <el-option label="QwenPaw" value="qwenpaw" />
            <el-option label="墨白" value="mo_bai" />
            <el-option label="灵音" value="lingyin" />
            <el-option label="墨彩" value="mocai" />
          </el-select>
        </el-form-item>
        <el-form-item label="类型">
          <el-select v-model="form.syncType" style="width: 150px">
            <el-option label="增量" value="incremental" />
            <el-option label="全量" value="full" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="trigger">触发同步</el-button>
          <el-button @click="loadData">刷新</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="list.records || []" border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="source" label="来源" width="120" />
        <el-table-column prop="syncType" label="类型" width="120" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="processedCount" label="处理数" width="100" />
        <el-table-column prop="successCount" label="成功" width="90" />
        <el-table-column prop="failedCount" label="失败" width="90" />
        <el-table-column prop="createdAt" label="创建时间" min-width="170" />
      </el-table>
      <div class="pager">
        <el-pagination
          background
          layout="total, sizes, prev, pager, next"
          :total="list.total || 0"
          v-model:current-page="page.page"
          v-model:page-size="page.pageSize"
          :page-sizes="[20, 50, 100]"
          @change="loadData"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { listSyncTasks, triggerSyncTask } from '@/api/sync'

const list = reactive({ records: [], total: 0 })
const page = reactive({ page: 1, pageSize: 20 })
const form = reactive({ source: 'qwenpaw', syncType: 'incremental' })

const loadData = async () => {
  const res = await listSyncTasks({ page: page.page, pageSize: page.pageSize })
  Object.assign(list, res.data.data || { records: [], total: 0 })
}

const trigger = async () => {
  await triggerSyncTask({ source: form.source, syncType: form.syncType })
  ElMessage.success('已触发同步任务')
  await loadData()
}

onMounted(loadData)
</script>

<style scoped>
.mb16 { margin-bottom: 16px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
</style>
