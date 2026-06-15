# API Flow

```mermaid
flowchart LR
    User["User Browser"] --> Frontend["Frontend UI"]
    Frontend --> Gateway["FastAPI Gateway :8000"]
    Gateway --> Auth["JWT Validation"]
    Gateway --> Backend["Spring Boot Backend :8081"]
    Backend --> DB["PostgreSQL settings_config_db"]
    Backend --> Audit["audit_log"]
    DB --> Backend
    Backend --> Gateway
    Gateway --> Frontend
```

## Main Endpoints

| Layer | Method | Endpoint | Purpose |
|---|---|---|---|
| Gateway | POST | `/auth/login` | Validate demo user and issue JWT |
| Gateway | GET | `/api/dashboard` | Proxy dashboard request |
| Gateway | PUT | `/api/settings/value` | Proxy setting update request |
| Spring Boot | GET | `/api/dashboard` | Load applications, profiles, settings, audit logs |
| Spring Boot | PUT | `/api/settings/value` | Validate and persist setting value |
| Spring Boot | GET | `/api/health` | Backend health check |
