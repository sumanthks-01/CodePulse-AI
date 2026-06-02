# 🌐 CodePulse AI — REST API Specification

This document details the REST API endpoints exposed by the CodePulse AI Spring Boot backend. All requests and responses use the `application/json` content type.

---

## 🔒 Authentication & Headers

Apart from the registration and login endpoints, **all endpoints require a JSON Web Token (JWT)** in the authorization header:

```http
Authorization: Bearer <your_jwt_token>
```

---

## 🔑 Authentication Endpoints

### 1. Register User
* **Method & Path**: `POST /api/auth/register`
* **Request Body**:
```json
{
  "username": "coder_dev",
  "email": "coder@example.com",
  "password": "securepassword123",
  "fullName": "Alice Smith"
}
```
* **Success Response (`201 Created`)**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJjb2Rlck...",
  "username": "coder_dev",
  "email": "coder@example.com",
  "role": "USER"
}
```

### 2. Login User
* **Method & Path**: `POST /api/auth/login`
* **Request Body**:
```json
{
  "email": "coder@example.com",
  "password": "securepassword123"
}
```
* **Success Response (`200 OK`)**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJjb2Rlck...",
  "username": "coder_dev",
  "email": "coder@example.com",
  "role": "USER"
}
```

### 3. User Profile
* **Method & Path**: `GET /api/auth/profile`
* **Success Response (`200 OK`)**:
```json
{
  "id": 1,
  "username": "coder_dev",
  "email": "coder@example.com",
  "fullName": "Alice Smith",
  "avatarUrl": "http://example.com/avatar.png",
  "role": "USER"
}
```

---

## ⚙️ User Settings Endpoints

### 1. Get Settings
* **Method & Path**: `GET /api/settings`
* **Success Response (`200 OK`)** (Note the masked API Key):
```json
{
  "aiProvider": "gemini",
  "aiApiKey": "************ef34",
  "aiBaseUrl": null,
  "aiModel": "gemini-2.0-flash",
  "minDailyMinutes": 30,
  "minDailyEvents": 10,
  "theme": "dark"
}
```

### 2. Update Settings
* **Method & Path**: `PATCH /api/settings`
* **Request Body** (Allows partial updates):
```json
{
  "aiProvider": "openai",
  "aiApiKey": "sk-proj-myrealopenaikey...",
  "aiModel": "gpt-4o-mini",
  "minDailyMinutes": 45
}
```
* **Success Response (`200 OK`)**:
```json
{
  "aiProvider": "openai",
  "aiApiKey": "************ey...",
  "aiBaseUrl": null,
  "aiModel": "gpt-4o-mini",
  "minDailyMinutes": 45,
  "minDailyEvents": 10,
  "theme": "dark"
}
```

---

## 💻 Activity Tracking Endpoints

### 1. Post Activity Event
* **Method & Path**: `POST /api/activity/event`
* **Request Body**:
```json
{
  "eventType": "FILE_SAVE",
  "language": "Java",
  "filePath": "/Project/CodePulse-AI/backend/src/main/java/com/codepulse/api/config/SecurityConfig.java",
  "fileName": "SecurityConfig.java",
  "projectName": "CodePulse-AI",
  "lineCount": 107
}
```
* **Success Response (`200 OK`)**:
```json
{
  "message": "Activity recorded successfully"
}
```

### 2. Get Today's Summary
* **Method & Path**: `GET /api/activity/today`
* **Success Response (`200 OK`)**:
```json
{
  "totalMinutes": 42,
  "eventCount": 28,
  "primaryLanguage": "Java",
  "projectName": "CodePulse-AI"
}
```

### 3. Get Activity History (Paginated)
* **Method & Path**: `GET /api/activity/history?page=0&size=10`
* **Success Response (`200 OK`)**:
```json
{
  "content": [
    {
      "id": 145,
      "eventType": "FILE_SAVE",
      "language": "Java",
      "fileName": "SecurityConfig.java",
      "projectName": "CodePulse-AI",
      "lineCount": 107,
      "createdAt": "2026-06-02T16:20:00Z"
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10
  },
  "totalElements": 145,
  "totalPages": 15
}
```

---

## 🔥 Streak Endpoints

### 1. Get Current Streak
* **Method & Path**: `GET /api/streak/current`
* **Success Response (`200 OK`)**:
```json
{
  "currentStreak": 5,
  "bestStreak": 12,
  "lastActiveDate": "2026-06-02",
  "totalActiveDays": 24
}
```

---

## 🤖 Practice Questions Endpoints

### 1. Generate Practice Question
* **Method & Path**: `POST /api/questions/generate`
* **Request Body**:
```json
{
  "topic": "Binary Search",
  "difficulty": "MEDIUM",
  "language": "Java"
}
```
* **Success Response (`200 OK`)**:
```json
{
  "id": 12,
  "topic": "Binary Search",
  "difficulty": "MEDIUM",
  "questionText": "Implement binary search to find an element in a sorted list. If the element is not found, return -1...",
  "hints": "1. Find middle index. 2. Compare. 3. Recurse or iterate.",
  "completed": false,
  "createdAt": "2026-06-02T16:20:00Z"
}
```

### 2. List User Questions
* **Method & Path**: `GET /api/questions`
* **Success Response (`200 OK`)**:
```json
[
  {
    "id": 12,
    "topic": "Binary Search",
    "difficulty": "MEDIUM",
    "questionText": "Implement binary search...",
    "hints": "1. Find middle index...",
    "completed": false,
    "createdAt": "2026-06-02T16:20:00Z"
  }
]
```

### 3. Update Question Solution/Status
* **Method & Path**: `PATCH /api/questions/{id}`
* **Request Body**:
```json
{
  "answerText": "public int binarySearch(int[] arr, int target) { ... }",
  "completed": true
}
```
* **Success Response (`200 OK`)**:
```json
{
  "id": 12,
  "topic": "Binary Search",
  "difficulty": "MEDIUM",
  "questionText": "Implement binary search...",
  "answerText": "public int binarySearch(int[] arr, int target) { ... }",
  "completed": true,
  "updatedAt": "2026-06-02T16:22:00Z"
}
```
