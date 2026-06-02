# 🚀 CodePulse AI — Quick Start Guide

## Prerequisites
- **Java 26** (already on your machine)
- **Node.js 24** (already installed)
- **Docker Desktop** (for MySQL)
- **MySQL** (or start via Docker)

---

## Step 1 — Start the Database

```bash
# From the project root
docker-compose up -d
```

This starts a MySQL 8 container on host port 3307 (mapping to 3306 in the container) with the `codepulse` database. This avoids conflicts with any locally installed MySQL.

**OR** — if you prefer your existing MySQL:
```sql
CREATE DATABASE codepulse CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'codepulse'@'localhost' IDENTIFIED BY 'codepulse_dev_password';
GRANT ALL PRIVILEGES ON codepulse.* TO 'codepulse'@'localhost';
FLUSH PRIVILEGES;
```

---

## Step 2 — Configure the Backend

```bash
cd backend/springboot-api
cp .env.example .env
```

The `.env` file already has working dev values. Edit them if needed:
- `DATABASE_URL` — MySQL connection string (should point to `localhost:3307`)
- `DATABASE_USERNAME` / `DATABASE_PASSWORD` — DB credentials (`codepulse` / `codepulse_dev_password`)
- `JWT_SECRET` — Base64-encoded 256-bit secret

---

## Step 3 — Start the Backend

```bash
cd backend/springboot-api

# Compile the project and copy dependencies
mvn clean compile
mvn dependency:copy-dependencies

# Run the application directly using java:
$env:DATABASE_URL="jdbc:mysql://localhost:3307/codepulse"; $env:DATABASE_USERNAME="codepulse"; $env:DATABASE_PASSWORD="codepulse_dev_password"; $env:JWT_SECRET="dGhpcyBpcyBhIHZlcnkgbG9uZyBhbmQgc2VjdXJlIHNlY3JldCBrZXkgZm9yIGRldmVsb3BtZW50IG9ubHkhISE="; $env:JWT_EXPIRATION="86400000"; $env:SERVER_PORT="8080"; $env:CORS_ALLOWED_ORIGINS="http://localhost:5173"; java -cp "target/classes;target/dependency/*" com.codepulse.api.CodePulseApplication
```

The API starts at **http://localhost:8080**

---

## Step 4 — Start the Frontend

```bash
cd frontend/react-dashboard
npm run dev
```

The dashboard opens at **http://localhost:5173**

---

## Step 5 — Install the VS Code Extension (Dev Mode)

```bash
cd extension/vscode-extension
npm install
npm run compile
```

Then in VS Code: `F5` → opens Extension Development Host.

Configure in VS Code settings:
```json
{
  "codepulse.apiUrl": "http://localhost:8080/api",
  "codepulse.heartbeatInterval": 30
}
```

---

## API Endpoints Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register account |
| POST | `/api/auth/login` | Login → JWT |
| GET | `/api/auth/profile` | My profile |
| GET/PATCH | `/api/settings` | AI provider config |
| POST | `/api/activity/event` | Record VS Code event |
| GET | `/api/activity/today` | Today's summary |
| GET | `/api/activity/history` | Paginated history |
| GET | `/api/streak/current` | Streak data |
| GET | `/api/analytics?days=7` | 7/30-day analytics |
| POST | `/api/questions/generate` | AI generate question |
| GET | `/api/questions` | List questions |
| PATCH | `/api/questions/{id}` | Update status/solution |

---

## AI Providers

Configure your AI provider in **Settings → AI Provider**:

| Provider | Models | Base URL Required |
|----------|--------|-------------------|
| Google Gemini | gemini-2.0-flash, gemini-1.5-pro | ❌ |
| OpenAI | gpt-4o, gpt-4o-mini | ❌ |
| Anthropic Claude | claude-3-5-sonnet-20241022 | ❌ |
| Groq (OpenAI compatible) | llama-3.3-70b-versatile | ✅ https://api.groq.com/openai/v1 |
| Together AI | any model | ✅ https://api.together.xyz/v1 |
| Any OpenAI API | any model | ✅ custom URL |
