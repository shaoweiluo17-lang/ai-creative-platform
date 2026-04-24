<template>
  <div>
    <h2>小说详情</h2>
    <el-card class="mb16">
      <div><strong>书名：</strong>{{ novel.title }}</div>
      <div><strong>简介：</strong>{{ novel.summary }}</div>
      <div><strong>状态：</strong>{{ novel.status }}</div>
    </el-card>

    <el-card class="mb16">
      <template #header>
        <div class="header-row">
          <span>大纲管理</span>
          <el-button type="primary" size="small" @click="saveOutlineAction">保存大纲</el-button>
        </div>
      </template>
      <el-form label-width="90px">
        <el-form-item label="世界观">
          <el-input v-model="outline.worldSetting" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="角色">
          <el-input v-model="outline.characters" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="主线剧情">
          <el-input v-model="outline.mainPlot" type="textarea" :rows="4" />
        </el-form-item>
        <el-form-item label="卷规划">
          <el-input v-model="outline.volumePlan" type="textarea" :rows="3" />
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <template #header>章节列表</template>
      <el-table :data="chapters" border>
        <el-table-column prop="chapterNo" label="章节号" width="100" />
        <el-table-column prop="title" label="标题" min-width="220" />
        <el-table-column prop="wordCount" label="字数" width="100" />
        <el-table-column prop="status" label="状态" width="100" />
        <el-table-column prop="updatedAt" label="更新时间" min-width="180" />
        <el-table-column label="操作" width="280">
          <template #default="{ row }">
            <el-button size="small" @click="openVersionDialog(row)">版本历史</el-button>
            <el-button size="small" type="primary" plain @click="openRelationDialog(row)">关联资产</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="versionDialog.visible" title="章节版本历史" width="760px">
      <el-table :data="versionDialog.versions" border max-height="420">
        <el-table-column prop="versionNo" label="版本号" width="90" />
        <el-table-column prop="title" label="标题" min-width="180" />
        <el-table-column prop="wordCount" label="字数" width="90" />
        <el-table-column prop="changeNote" label="变更说明" width="120" />
        <el-table-column prop="createdAt" label="创建时间" min-width="170" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="rollback(row)">回滚</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>

    <el-dialog v-model="relationDialog.visible" title="章节资产关联" width="780px">
      <el-form :inline="true" :model="relationForm" class="mb16">
        <el-form-item label="目标类型">
          <el-select v-model="relationForm.targetType" style="width: 140px">
            <el-option label="音乐" value="music" />
            <el-option label="插图" value="image" />
          </el-select>
        </el-form-item>
        <el-form-item label="目标ID">
          <el-input v-model="relationForm.targetId" style="width: 160px" placeholder="资源ID" />
        </el-form-item>
        <el-form-item label="关系">
          <el-input v-model="relationForm.relationType" style="width: 140px" placeholder="bgm/cover/reference" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="addRelation">新增关联</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="relationDialog.relations" border max-height="420">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="targetType" label="类型" width="120" />
        <el-table-column prop="targetId" label="目标ID" width="120" />
        <el-table-column prop="relationType" label="关系" width="140" />
        <el-table-column prop="sortOrder" label="排序" width="90" />
        <el-table-column prop="createdAt" label="创建时间" min-width="170" />
        <el-table-column label="操作" width="100">
          <template #default="{ row }">
            <el-button type="danger" size="small" @click="removeRelation(row)">解绑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getNovel,
  listChapters,
  getOutline,
  saveOutline,
  listChapterVersions,
  rollbackChapterVersion
} from '@/api/novel'
import { listRelations, bindRelation, unbindRelation } from '@/api/relation'

const route = useRoute()
const novel = reactive({})
const chapters = ref([])
const outline = reactive({
  worldSetting: '',
  characters: '',
  mainPlot: '',
  volumePlan: ''
})

const versionDialog = reactive({
  visible: false,
  chapterId: null,
  versions: []
})

const relationDialog = reactive({
  visible: false,
  chapterId: null,
  relations: []
})

const relationForm = reactive({
  targetType: 'music',
  targetId: '',
  relationType: 'reference'
})

const novelId = () => route.params.id

const loadData = async () => {
  const id = novelId()
  const [n, c, o] = await Promise.all([getNovel(id), listChapters(id), getOutline(id)])
  Object.assign(novel, n.data.data || {})
  chapters.value = c.data.data || []
  Object.assign(outline, o.data.data || {
    worldSetting: '',
    characters: '',
    mainPlot: '',
    volumePlan: ''
  })
}

const saveOutlineAction = async () => {
  await saveOutline(novelId(), {
    worldSetting: outline.worldSetting,
    characters: outline.characters,
    mainPlot: outline.mainPlot,
    volumePlan: outline.volumePlan
  })
  ElMessage.success('大纲已保存')
}

const openVersionDialog = async (row) => {
  versionDialog.visible = true
  versionDialog.chapterId = row.id
  const res = await listChapterVersions(row.id)
  versionDialog.versions = res.data.data || []
}

const rollback = async (row) => {
  await ElMessageBox.confirm(`确认回滚到版本 ${row.versionNo} 吗？`, '提示', { type: 'warning' })
  await rollbackChapterVersion(versionDialog.chapterId, row.versionNo)
  ElMessage.success('回滚成功')
  versionDialog.visible = false
  await loadData()
}

const openRelationDialog = async (row) => {
  relationDialog.visible = true
  relationDialog.chapterId = row.id
  await loadRelations()
}

const loadRelations = async () => {
  const res = await listRelations(relationDialog.chapterId)
  relationDialog.relations = res.data.data || []
}

const addRelation = async () => {
  if (!relationForm.targetId) {
    ElMessage.warning('请填写目标ID')
    return
  }
  await bindRelation(relationDialog.chapterId, {
    targetType: relationForm.targetType,
    targetId: Number(relationForm.targetId),
    relationType: relationForm.relationType || 'reference'
  })
  relationForm.targetId = ''
  ElMessage.success('关联成功')
  await loadRelations()
}

const removeRelation = async (row) => {
  await ElMessageBox.confirm('确认解绑该关联吗？', '提示', { type: 'warning' })
  await unbindRelation(relationDialog.chapterId, row.id)
  ElMessage.success('解绑成功')
  await loadRelations()
}

onMounted(loadData)
</script>

<style scoped>
.mb16 { margin-bottom: 16px; }
.header-row { display: flex; justify-content: space-between; align-items: center; }
</style>
