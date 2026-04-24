# API 规范（Phase 1）

Base URL: /api
认证: Bearer JWT

## 1. 模型调用监控

### 1.1 获取监控概览
GET /monitor/overview

Query:
- startTime (ISO)
- endTime (ISO)
- modelNames (逗号分隔)
- status (all|success|failed)
- agentId (optional)

Response:
{
  "code": 200,
  "data": {
    "totalCalls": 1200,
    "successCalls": 1100,
    "failedCalls": 100,
    "successRate": 91.67,
    "avgLatencyMs": 832.5,
    "p95LatencyMs": 2140.0
  }
}

### 1.2 调用量趋势
GET /monitor/trends/call-count

Response data: [{"time":"2026-04-24T10:01:00","count":32}]

### 1.3 耗时趋势
GET /monitor/trends/latency

Response data: [{"time":"...","avgLatencyMs":820,"p95LatencyMs":2100}]

### 1.4 调用明细
GET /monitor/logs

Query:
- page, pageSize
- startTime,endTime
- modelNames,status,agentId
- keyword (requestId/error)

### 1.5 导出明细
GET /monitor/logs/export
返回 CSV 文件

## 2. 小说管理

### 2.1 小说列表
GET /novels
Query: page,pageSize,keyword,status,tags

### 2.2 新建小说
POST /novels
Body:
{
  "title":"书名",
  "summary":"简介",
  "category":"玄幻",
  "tags":["热血","成长"]
}

### 2.3 小说详情
GET /novels/{id}

### 2.4 更新小说
PUT /novels/{id}

### 2.5 大纲查询/保存
GET /novels/{id}/outline
PUT /novels/{id}/outline

Body:
{
  "worldSetting":"...",
  "characters":"...",
  "mainPlot":"...",
  "volumePlan":"..."
}

## 3. 章节管理

### 3.1 章节列表
GET /novels/{id}/chapters

### 3.2 新增章节
POST /novels/{id}/chapters
Body:
{
  "chapterNo":1,
  "title":"第一章",
  "content":"正文"
}

### 3.3 更新章节（自动生成新版本）
PUT /chapters/{chapterId}

### 3.4 删除章节
DELETE /chapters/{chapterId}

### 3.5 章节版本列表
GET /chapters/{chapterId}/versions

### 3.6 版本回滚
POST /chapters/{chapterId}/versions/{versionNo}/rollback

## 4. 章节资源关联

### 4.1 查询关联
GET /chapters/{chapterId}/relations

### 4.2 绑定资源
POST /chapters/{chapterId}/relations
Body:
{
  "targetType":"illustration",
  "targetId":1001,
  "relationType":"primary"
}

### 4.3 解绑资源
DELETE /chapters/{chapterId}/relations/{relationId}

## 5. 同步任务

### 5.1 任务列表
GET /sync/tasks

### 5.2 手动触发同步
POST /sync/tasks/trigger
Body:
{
  "source":"qwenpaw",
  "syncType":"incremental"
}

### 5.3 任务详情
GET /sync/tasks/{id}
