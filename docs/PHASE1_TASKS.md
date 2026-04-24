# 开发任务拆解（Phase 1 / Phase 2）

## A. 后端任务（Java/Spring Boot）

1. 基础工程搭建 ✅
- 创建 Spring Boot 项目、接入 MyBatis-Plus
- 配置 application.yml

2. 数据库与实体 ✅
- 执行 schema_phase1.sql
- Entity/Mapper/Service/Controller 已建

3. 监控模块 ✅
- /monitor/overview
- /monitor/trends/call-count（已从 ai_call_agg_minute 查询）
- /monitor/trends/latency（已从 ai_call_agg_minute 查询）
- /monitor/logs
- /monitor/logs/export

4. 小说模块 ✅
- novel CRUD
- outline 查询/更新
- chapter CRUD + version 自动快照
- version rollback

5. 关系模块 ✅
- chapter relation 绑定/解绑/查询

6. 同步模块（mock）✅
- sync_task 分页查询
- trigger 接口
- 任务详情接口
- qwenpaw/mo_bai 适配器真实接入（待下一阶段）

7. 测试 ⏳
- Service 单测（待补）
- Controller 集成测试（待补）

## B. 前端任务（Vue3）

1. 项目骨架 ✅
- Layout、菜单、路由

2. 监控页面 ✅
- 筛选条
- KPI 卡片
- 趋势数据展示（当前表格版）
- 明细表 + 分页 + 导出

3. 小说页面 ✅
- 小说列表页（筛选+分页）
- 小说详情页（基本信息 + 大纲 + 章节）
- 版本历史弹窗 + 回滚

4. 关系管理 ✅
- 章节关联弹窗（音乐/插图）

5. 同步任务页 ✅
- 触发任务 + 分页列表

## C. QA 验收清单

- [x] 监控趋势读取聚合表
- [x] 导出 CSV 字段完整性
- [x] 章节版本回滚链路
- [x] 关联绑定/解绑链路
- [ ] 编译通过（需在 Win11/NAS 环境执行）
- [ ] 前后端联调走查（真实数据）
- [ ] 自动化测试补齐

