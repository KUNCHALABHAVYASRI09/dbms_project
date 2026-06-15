# Settings and Configuration Management UI

## Problem Identification

Modern applications run across many environments such as Development, QA, and Production. Teams often keep configuration in spreadsheets, chat messages, or untracked files. This creates security risk, inconsistent deployments, and no clear history of who changed what.

This DBMS project provides a centralized Settings and Configuration Management UI where authenticated users can manage applications, environments, setting definitions, configuration profiles, setting values, versions, and audit logs.

## Main Actors

- Admin: manages all settings and can promote profiles.
- Configuration Manager: edits configuration values for assigned applications.
- Viewer: can inspect profiles and audit history.

## Frontend Flow

1. User logs in through the FastAPI API Gateway.
2. Gateway returns a JWT access token.
3. Frontend stores the token in browser session storage.
4. Dashboard loads applications, profiles, setting values, and audit logs.
5. User edits a setting value.
6. Gateway validates JWT and forwards the request to Spring Boot.
7. Spring Boot validates business rules and writes to PostgreSQL.
8. Audit log records the change.

## Normalized Database Design

The schema is normalized to 3NF/BCNF:

- User data is separated into `app_user`.
- Applications are separated from environments.
- Setting definitions are separated from actual environment/profile-specific values.
- Categories are separated to avoid repeating category metadata.
- Configuration versions are stored independently from mutable setting values.
- Audit logs are append-only and reference the actor and changed entity.

## Major Relations

- `application.owner_user_id` references `app_user.user_id`.
- `setting_definition.application_id` references `application.application_id`.
- `setting_definition.category_id` references `setting_category.category_id`.
- `configuration_profile.application_id` references `application.application_id`.
- `configuration_profile.environment_id` references `environment.environment_id`.
- `setting_value.profile_id` references `configuration_profile.profile_id`.
- `setting_value.setting_id` references `setting_definition.setting_id`.
- `configuration_version.profile_id` references `configuration_profile.profile_id`.

## Security

- FastAPI Gateway authenticates users and issues JWT tokens.
- Spring Boot validates the same JWT secret for protected backend routes.
- The frontend never calls Spring Boot directly in normal flow; it calls the gateway.
- Role values are included in the JWT for authorization.

## Technology Stack

- Frontend: HTML, CSS, JavaScript, VS Code
- API Gateway: FastAPI, PyJWT, HTTPX
- Backend: Spring Boot, Spring Security, Spring Data JPA, Validation
- Database: PostgreSQL, pgAdmin

## Review Highlights

- Secure JWT authentication.
- Normalized PostgreSQL schema with constraints and foreign keys.
- End-to-end flow from UI to gateway to backend to database.
- Audit logging for configuration changes.
- Colorful dashboard interface with meaningful DBMS workflows.
