# AI Creative Platform

当前状态：**Phase 1 设计完成 + Phase 2 核心功能已落地（可联调）**。

## 已完成能力

### 后端（Spring Boot + MyBatis-Plus）
- 监控模块
  - `GET /api/monitor/overview`
  - `GET /api/monitor/trends/call-count`（读取 `ai_call_agg_minute`）
  - `GET /api/monitor/trends/latency`（读取 `ai_call_agg_minute`）
  - `GET /api/monitor/logs`（筛选+分页）
  - `GET /api/monitor/logs/export`（CSV 导出）
- 小说模块
  - novel 列表/详情/新增/更新
  - outline 查询与保存
  - chapter 列表/新增/更新/删除
  - chapter version 列表与回滚
- 关系模块
  - chapter 与音乐/插图关系：查询/绑定/解绑
- 同步模块（mock）
  - 同步任务分页查询
  - 触发同步任务
  - 任务详情

### 前端（Vue3 + Element Plus）
- 监控页：筛选、KPI、趋势表、日志分页、CSV 导出
- 小说列表页：筛选、分页、跳转详情
- 小说详情页：大纲编辑保存、章节版本历史与回滚、资产关联弹窗
- 同步任务页：触发任务、任务列表分页

## 目录
- `docs/`：PRD、架构、API、DDL、任务拆解
- `backend/`：Spring Boot 项目
- `frontend/`：Vue3 项目

## 快速开始

### 1) 建库
执行：`docs/schema_phase1.sql`

### 2) 启动后端
```bash
cd backend
mvn clean package -DskipTests
java -jar target/platform-backend-1.0.0.jar
```

### 3) 启动前端
```bash
cd frontend
npm install
npm run dev
```

访问：`http://localhost:3000`

## 说明
- 当前环境未内置 Java/Maven，未在此容器执行编译；请在 Win11/NAS 环境完成编译联调。
- 同步适配器目前为 mock 流程，后续可接入 QwenPaw / 墨白 / 灵音 / 墨彩真实接口。
