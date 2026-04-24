# Phase 1 技术方案与架构

## 1. 技术栈
- 前端：Vue3 + Vite + Element Plus + ECharts
- 后端：Java 17 + Spring Boot 3 + MyBatis-Plus
- 数据库：MySQL 8
- 鉴权：JWT

## 2. 分层架构

- presentation: controller
- application: service
- domain: entity + business rules
- infrastructure: mapper + scheduler + external adapter

## 3. 数据流

### 3.1 QwenPaw 调用监控数据流
1. 定时任务从 QwenPaw 日志源拉取调用记录
2. 写入 ai_call_log
3. 每分钟聚合写入 ai_call_agg_minute
4. 监控 API 优先查询聚合表，明细查日志表

### 3.2 墨白小说数据流
1. 拉取墨白任务结果
2. upsert novel / novel_outline / novel_chapter
3. 创建 novel_chapter_version 快照
4. 前端展示并支持人工编辑

## 4. 模块拆分

- monitor-module
  - MonitorController
  - MonitorService
  - AiCallLogMapper / AiCallAggMapper

- novel-module
  - NovelController
  - NovelService
  - NovelOutlineService
  - ChapterService

- relation-module
  - RelationController
  - ContentRelationService

- sync-module
  - SyncController
  - SyncTaskService
  - QwenpawSyncJob / MoBaiSyncJob

## 5. 权限
- MONITOR_VIEW
- NOVEL_VIEW / NOVEL_EDIT
- RELATION_EDIT
- SYNC_ADMIN

## 6. 索引策略
- ai_call_log: (start_time), (model_name,start_time), (status,start_time)
- ai_call_agg_minute: (bucket_time), (model_name,bucket_time)
- novel_chapter: (novel_id,chapter_no)
- content_relation: (source_type,source_id), (target_type,target_id)

## 7. Phase 1 交付物
1. PRD
2. SQL DDL
3. REST API 规范
4. 前端页面原型（低保真）
5. 开发任务拆解（后端/前端/测试）
