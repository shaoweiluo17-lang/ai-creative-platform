# AI 创作运营管理平台（Phase 1 交付）

本目录为 Phase 1 的需求与设计交付成果。

## 文档清单

1. `PRD_PHASE1.md`：产品需求文档（范围、功能、验收）
2. `ARCHITECTURE_PHASE1.md`：技术架构与模块设计
3. `API_PHASE1.md`：REST API 规范（监控+小说+关系+同步）
4. `schema_phase1.sql`：MySQL 数据库 DDL
5. `PHASE1_TASKS.md`：开发任务拆解（后端/前端/QA）

## 建议执行顺序

1. 建库：执行 `schema_phase1.sql`
2. 后端：按 API 文档实现 Controller/Service/Mapper
3. 前端：先实现监控页，再实现小说详情页
4. 联调：用 `sync_task` + mock 适配器模拟外部数据源
5. 验收：按 `PHASE1_TASKS.md` QA 清单走查

## 关键口径

- 成功率 = success_calls / total_calls
- 监控趋势优先读取 `ai_call_agg_minute`
- 章节每次保存创建 `novel_chapter_version`
- 章节与音乐/插图通过 `content_relation` 建立关系
