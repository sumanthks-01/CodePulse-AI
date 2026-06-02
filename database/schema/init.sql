-- =============================================================
-- CodePulse AI — Database Schema
-- MySQL 8.0+
-- =============================================================

CREATE DATABASE IF NOT EXISTS codepulse
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE codepulse;

-- -------------------------------------------------------------
-- Table: users
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(50)  NOT NULL UNIQUE,
    email       VARCHAR(255) NOT NULL UNIQUE,
    password    VARCHAR(255) NOT NULL,
    full_name   VARCHAR(100),
    avatar_url  VARCHAR(500),
    role        ENUM('USER', 'ADMIN') NOT NULL DEFAULT 'USER',
    enabled     BOOLEAN NOT NULL DEFAULT TRUE,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_users_email (email),
    INDEX idx_users_username (username)
) ENGINE=InnoDB;

-- -------------------------------------------------------------
-- Table: user_settings
-- Stores per-user AI provider configuration
-- ai_api_key is stored as-is; in production consider AES encryption
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS user_settings (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL UNIQUE,
    -- AI Provider: gemini | openai | anthropic | openai_compatible (groq, together, etc.)
    ai_provider     VARCHAR(50)  DEFAULT 'gemini',
    ai_api_key      TEXT,
    ai_base_url     VARCHAR(500),
    ai_model        VARCHAR(100) DEFAULT 'gemini-2.0-flash',
    -- Streak thresholds
    min_daily_minutes   INT NOT NULL DEFAULT 30,
    min_daily_events    INT NOT NULL DEFAULT 10,
    -- Theme preference
    theme           ENUM('dark', 'light', 'system') DEFAULT 'dark',
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_user_settings_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- -------------------------------------------------------------
-- Table: activities
-- Individual coding events sent by the VS Code extension
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS activities (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    event_type      ENUM('FILE_OPEN', 'FILE_SAVE', 'DEBUG_START', 'DEBUG_STOP', 'HEARTBEAT') NOT NULL,
    language        VARCHAR(50),
    file_path       VARCHAR(500),
    file_name       VARCHAR(255),
    project_name    VARCHAR(255),
    line_count      INT,
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_activities_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_activities_user_date (user_id, created_at),
    INDEX idx_activities_language (user_id, language)
) ENGINE=InnoDB;

-- -------------------------------------------------------------
-- Table: coding_sessions
-- Aggregated session blocks (start → end with inactivity gap > 5 min)
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS coding_sessions (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    start_time          DATETIME NOT NULL,
    end_time            DATETIME,
    duration_minutes    INT DEFAULT 0,
    primary_language    VARCHAR(50),
    project_name        VARCHAR(255),
    activity_count      INT DEFAULT 0,
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_coding_sessions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_coding_sessions_user_date (user_id, start_time)
) ENGINE=InnoDB;

-- -------------------------------------------------------------
-- Table: streaks
-- One row per user — updated on each activity event
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS streaks (
    id                  BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id             BIGINT NOT NULL UNIQUE,
    current_streak      INT NOT NULL DEFAULT 0,
    best_streak         INT NOT NULL DEFAULT 0,
    last_active_date    DATE,
    total_active_days   INT NOT NULL DEFAULT 0,
    created_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_streaks_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
) ENGINE=InnoDB;

-- -------------------------------------------------------------
-- Table: questions
-- AI-generated practice questions per user
-- -------------------------------------------------------------
CREATE TABLE IF NOT EXISTS questions (
    id              BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    topic           VARCHAR(100) NOT NULL,
    difficulty      ENUM('EASY', 'MEDIUM', 'HARD') NOT NULL DEFAULT 'MEDIUM',
    question_text   TEXT NOT NULL,
    answer_text     TEXT,
    hints           TEXT,
    tags            VARCHAR(500),
    completed       BOOLEAN NOT NULL DEFAULT FALSE,
    ai_provider     VARCHAR(50),
    ai_model        VARCHAR(100),
    created_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_questions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_questions_user (user_id),
    INDEX idx_questions_topic (user_id, topic),
    INDEX idx_questions_completed (user_id, completed)
) ENGINE=InnoDB;
