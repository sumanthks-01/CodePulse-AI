# 📐 CodePulse AI — Architecture Design Document

This document provides a detailed overview of the system architecture, database schema, extension telemetry mechanism, session boundary calculation logic, and AI prompt routing implementation of the **CodePulse AI** application.

---

## 🏛️ System Overview

CodePulse AI uses a decoupled client-server architecture consisting of three main tiers:

```
[ VS Code Editor ]  ──(HTTP Heartbeats/Events)──>  [ Spring Boot REST API ]
                                                          │          │
[ React Dashboard ]  ◄──(JWT REST Queries)────────┘          │
                                                             ▼
                                                    [ MySQL Database ]
                                                    [ AI Provider APIs ]
```

1. **Telemetry Collector (VS Code Extension)**: Runs in the background of the user's workspace, gathering activity metrics and periodically sending heartbeats to the REST API.
2. **REST Core (Spring Boot API)**: A stateless, JWT-authenticated API server that handles auth, records activity events, aggregates sessions, evaluates streaks, and proxies AI requests.
3. **Analytics Dashboard (React + Vite)**: A responsive single-page application that interacts with the REST API to display interactive charts, heatmaps, streaks, and allow AI-driven question generation and practice.

---

## 🗄️ Database Architecture

The relational schema is configured in [init.sql](file:///D:/Project/CodePulse-AI/database/schema/init.sql) and mapped via Hibernate. Below is the structural details for each table:

### 1. `users`
Stores user profile information, roles, and account status.
* **Fields**:
  * `id` (BIGINT, PK, Auto-increment)
  * `username` (VARCHAR(50), Unique, Indexed)
  * `email` (VARCHAR(255), Unique, Indexed)
  * `password` (VARCHAR(255), BCrypt encrypted)
  * `full_name` (VARCHAR(100))
  * `avatar_url` (VARCHAR(500))
  * `role` (ENUM('USER', 'ADMIN'))
  * `enabled` (BOOLEAN, default TRUE)
  * `created_at` / `updated_at` (DATETIME)

### 2. `user_settings`
Manages per-user configurations, including AI keys and dashboard rules.
* **Fields**:
  * `id` (BIGINT, PK)
  * `user_id` (BIGINT, FK, Unique) - Links 1:1 to `users(id)`
  * `ai_provider` (VARCHAR(50)) - `gemini` | `openai` | `anthropic` | `openai_compatible`
  * `ai_api_key` (TEXT) - Stored as plaintext in DB; masked on client read.
  * `ai_base_url` (VARCHAR(500)) - Used for Groq, Together, or custom models.
  * `ai_model` (VARCHAR(100))
  * `min_daily_minutes` (INT, default 30) - Streak threshold
  * `min_daily_events` (INT, default 10) - Streak threshold
  * `theme` (ENUM('dark', 'light', 'system'))

### 3. `activities`
Logs individual activity heartbeats and file events reported from the editor.
* **Fields**:
  * `id` (BIGINT, PK)
  * `user_id` (BIGINT, FK) - Links to `users(id)` (Indexed with `created_at`)
  * `event_type` (ENUM('FILE_OPEN', 'FILE_SAVE', 'DEBUG_START', 'DEBUG_STOP', 'HEARTBEAT'))
  * `language` (VARCHAR(50))
  * `file_path` (VARCHAR(500))
  * `file_name` (VARCHAR(255))
  * `project_name` (VARCHAR(255))
  * `line_count` (INT)
  * `created_at` (DATETIME)

### 4. `coding_sessions`
Aggregates raw activity logs into continuous blocks of coding sessions.
* **Fields**:
  * `id` (BIGINT, PK)
  * `user_id` (BIGINT, FK) - Links to `users(id)`
  * `start_time` (DATETIME)
  * `end_time` (DATETIME)
  * `duration_minutes` (INT)
  * `primary_language` (VARCHAR(50))
  * `project_name` (VARCHAR(255))
  * `activity_count` (INT)

### 5. `streaks`
Keeps track of daily active coding streaks.
* **Fields**:
  * `id` (BIGINT, PK)
  * `user_id` (BIGINT, FK, Unique)
  * `current_streak` (INT)
  * `best_streak` (INT)
  * `last_active_date` (DATE)
  * `total_active_days` (INT)

### 6. `questions`
Contains AI-generated coding questions and user practice submissions.
* **Fields**:
  * `id` (BIGINT, PK)
  * `user_id` (BIGINT, FK)
  * `topic` (VARCHAR(100))
  * `difficulty` (ENUM('EASY', 'MEDIUM', 'HARD'))
  * `question_text` (TEXT)
  * `answer_text` (TEXT) - Code written by the user.
  * `hints` (TEXT)
  * `tags` (VARCHAR(500))
  * `completed` (BOOLEAN)
  * `ai_provider` (VARCHAR(50))
  * `ai_model` (VARCHAR(100))

---

## ⏱️ Coding Session Boundary Logic

Raw telemetry can result in thousands of individual heartbeats. To make this data meaningful, the backend implements a **Sessionizer** inside `ActivityService`:

```
Event A (10:00) ───(Inactivity < 5 min)───> Event B (10:03)  [Merged into Session X]
                                                    │
                                           (Gap >= 5 min)
                                                    ▼
Event C (10:10) ───────────────────────────────────────────> [Starts Session Y]
```

* **Calculation Rule**:
  1. When an `ActivityEventDto` is posted, the backend checks for the user's *most recent open session* (i.e. a session with an `end_time` within 5 minutes of the current event's `created_at`).
  2. If a session is found, it updates:
     - `end_time = event.created_at`
     - `duration_minutes = Math.max(1, (end_time - start_time) in minutes)`
     - `activity_count = activity_count + 1`
     - Updates `primary_language` and `project_name` if they differ.
  3. If no session is found, or the last one is older than 5 minutes, a new `CodingSession` record is created starting at `event.created_at`.

---

## 🔥 Streak Calculation Engine

The streak engine updates the user's daily streak automatically whenever a new activity event is recorded.

* **Eligibility Criteria**:
  A day is considered "Active" if the user has logged:
  $$\text{Coding Minutes} \ge \text{min\_daily\_minutes} \quad \mathbf{OR} \quad \text{Activity Event Count} \ge \text{min\_daily\_events}$$
  These values default to **30 minutes** and **10 events** but are customizable by the user in Settings.

* **Calculation Logic**:
  Upon recording an event, the system checks the `streaks` table for the user:
  1. If `last_active_date` is **today**, the user has already recorded activity today. It checks if the current activity pushes them past the thresholds to mark the day as active (if not already done).
  2. If `last_active_date` was **yesterday**:
     - If the user meets the thresholds for today, `current_streak` is incremented by 1.
     - `last_active_date` is set to today.
     - `best_streak` is updated if `current_streak > best_streak`.
  3. If `last_active_date` is **before yesterday** (there was a gap day):
     - The streak is broken. `current_streak` resets to 1.
     - `last_active_date` is set to today.

---

## 🤖 AI Prompt Routing Mechanism

The `AiQuestionService` processes question generation dynamically using the user's saved API credentials:

```
                  ┌──► User has Gemini settings ───► Call Google Gemini API
                  │
Generate Request ─┼──► User has Claude settings ───► Call Anthropic API
                  │
                  └──► User has Custom/Groq settings ─► Call OpenAI-compatible client
```

* **OpenAI Compatibility**:
  Groq, Together AI, OpenRouter, and local LLMs (like Ollama) all expose an OpenAI-compatible completion endpoint. The backend handles this dynamically by setting the `ai_base_url` to the user's custom URL (e.g. `https://api.groq.com/openai/v1`) and calling the OpenAI-compatible HTTP client template.
