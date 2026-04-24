-- AI 创作运营管理平台 Phase 1 DDL
-- MySQL 8+

CREATE DATABASE IF NOT EXISTS ai_creative_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE ai_creative_platform;

-- ========================
-- 1) 用户与权限（简化版）
-- ========================
CREATE TABLE IF NOT EXISTS user (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(64) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role VARCHAR(32) NOT NULL DEFAULT 'editor',
  status TINYINT NOT NULL DEFAULT 1,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ========================
-- 2) 模型调用监控
-- ========================
CREATE TABLE IF NOT EXISTS ai_call_log (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  request_id VARCHAR(128) NOT NULL,
  provider VARCHAR(64) NOT NULL,
  model_name VARCHAR(128) NOT NULL,
  agent_id VARCHAR(64) NULL,
  session_id VARCHAR(128) NULL,
  start_time DATETIME NOT NULL,
  end_time DATETIME NULL,
  latency_ms DECIMAL(12,2) NULL,
  status VARCHAR(16) NOT NULL COMMENT 'success|failed',
  http_code INT NULL,
  error_code VARCHAR(64) NULL,
  error_message TEXT NULL,
  input_tokens INT NULL,
  output_tokens INT NULL,
  total_tokens INT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_request_id (request_id),
  KEY idx_start_time (start_time),
  KEY idx_model_time (model_name, start_time),
  KEY idx_status_time (status, start_time),
  KEY idx_agent_time (agent_id, start_time)
);

CREATE TABLE IF NOT EXISTS ai_call_agg_minute (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  bucket_time DATETIME NOT NULL COMMENT '分钟桶，秒固定00',
  provider VARCHAR(64) NOT NULL,
  model_name VARCHAR(128) NOT NULL,
  agent_id VARCHAR(64) NULL,
  total_calls INT NOT NULL DEFAULT 0,
  success_calls INT NOT NULL DEFAULT 0,
  failed_calls INT NOT NULL DEFAULT 0,
  avg_latency_ms DECIMAL(12,2) NULL,
  p95_latency_ms DECIMAL(12,2) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_bucket_model_agent (bucket_time, provider, model_name, agent_id),
  KEY idx_bucket_time (bucket_time),
  KEY idx_model_bucket (model_name, bucket_time)
);

-- ========================
-- 3) 小说管理
-- ========================
CREATE TABLE IF NOT EXISTS novel (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  source VARCHAR(32) NOT NULL DEFAULT 'mo_bai',
  source_task_id VARCHAR(128) NULL,
  title VARCHAR(255) NOT NULL,
  summary TEXT NULL,
  category VARCHAR(64) NULL,
  tags JSON NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'draft' COMMENT 'draft|serializing|completed|archived',
  cover_url VARCHAR(512) NULL,
  created_by BIGINT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_title (title),
  KEY idx_status (status),
  KEY idx_source_task (source, source_task_id)
);

CREATE TABLE IF NOT EXISTS novel_outline (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  novel_id BIGINT NOT NULL,
  world_setting MEDIUMTEXT NULL,
  characters MEDIUMTEXT NULL,
  main_plot MEDIUMTEXT NULL,
  volume_plan MEDIUMTEXT NULL,
  updated_by BIGINT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_novel_outline (novel_id),
  CONSTRAINT fk_outline_novel FOREIGN KEY (novel_id) REFERENCES novel(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS novel_chapter (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  novel_id BIGINT NOT NULL,
  chapter_no INT NOT NULL,
  title VARCHAR(255) NOT NULL,
  content LONGTEXT NOT NULL,
  word_count INT NOT NULL DEFAULT 0,
  status VARCHAR(32) NOT NULL DEFAULT 'draft' COMMENT 'draft|published',
  source VARCHAR(32) NOT NULL DEFAULT 'mo_bai',
  source_task_id VARCHAR(128) NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_novel_chapter_no (novel_id, chapter_no),
  KEY idx_novel_updated (novel_id, updated_at),
  CONSTRAINT fk_chapter_novel FOREIGN KEY (novel_id) REFERENCES novel(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS novel_chapter_version (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  chapter_id BIGINT NOT NULL,
  version_no INT NOT NULL,
  title VARCHAR(255) NOT NULL,
  content LONGTEXT NOT NULL,
  word_count INT NOT NULL DEFAULT 0,
  change_note VARCHAR(255) NULL,
  created_by BIGINT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_chapter_version (chapter_id, version_no),
  KEY idx_chapter_created (chapter_id, created_at),
  CONSTRAINT fk_version_chapter FOREIGN KEY (chapter_id) REFERENCES novel_chapter(id) ON DELETE CASCADE
);

-- ========================
-- 4) 资产（音乐/插图）与关联
-- ========================
CREATE TABLE IF NOT EXISTS music_asset (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  source VARCHAR(32) NOT NULL DEFAULT 'ling_yin',
  source_task_id VARCHAR(128) NULL,
  title VARCHAR(255) NOT NULL,
  file_url VARCHAR(512) NOT NULL,
  duration_sec INT NULL,
  format VARCHAR(32) NULL,
  style VARCHAR(64) NULL,
  bpm INT NULL,
  mood_tags JSON NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'ready',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_music_title (title),
  KEY idx_music_source_task (source, source_task_id)
);

CREATE TABLE IF NOT EXISTS illustration_asset (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  source VARCHAR(32) NOT NULL DEFAULT 'mo_cai',
  source_task_id VARCHAR(128) NULL,
  title VARCHAR(255) NULL,
  file_url VARCHAR(512) NOT NULL,
  width INT NULL,
  height INT NULL,
  style VARCHAR(64) NULL,
  prompt_text TEXT NULL,
  seed VARCHAR(64) NULL,
  tags JSON NULL,
  status VARCHAR(32) NOT NULL DEFAULT 'ready',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_ill_source_task (source, source_task_id),
  KEY idx_ill_style (style)
);

CREATE TABLE IF NOT EXISTS content_relation (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  source_type VARCHAR(32) NOT NULL COMMENT 'chapter|novel',
  source_id BIGINT NOT NULL,
  target_type VARCHAR(32) NOT NULL COMMENT 'music|illustration',
  target_id BIGINT NOT NULL,
  relation_type VARCHAR(32) NOT NULL DEFAULT 'reference' COMMENT 'primary|reference|bgm',
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  UNIQUE KEY uk_content_relation (source_type, source_id, target_type, target_id, relation_type),
  KEY idx_source (source_type, source_id),
  KEY idx_target (target_type, target_id)
);

-- ========================
-- 5) 同步任务
-- ========================
CREATE TABLE IF NOT EXISTS sync_task (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  source VARCHAR(32) NOT NULL COMMENT 'qwenpaw|mo_bai|ling_yin|mo_cai',
  sync_type VARCHAR(32) NOT NULL DEFAULT 'incremental',
  status VARCHAR(16) NOT NULL DEFAULT 'pending' COMMENT 'pending|running|success|failed',
  started_at DATETIME NULL,
  ended_at DATETIME NULL,
  processed_count INT NOT NULL DEFAULT 0,
  success_count INT NOT NULL DEFAULT 0,
  failed_count INT NOT NULL DEFAULT 0,
  error_message TEXT NULL,
  extra JSON NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  KEY idx_source_status_time (source, status, created_at)
);
