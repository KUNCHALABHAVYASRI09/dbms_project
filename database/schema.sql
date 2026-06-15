CREATE TABLE app_user (
    user_id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    role VARCHAR(30) NOT NULL CHECK (role IN ('ADMIN', 'CONFIG_MANAGER', 'VIEWER')),
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE application (
    application_id BIGSERIAL PRIMARY KEY,
    app_code VARCHAR(40) NOT NULL UNIQUE,
    app_name VARCHAR(120) NOT NULL,
    owner_user_id BIGINT NOT NULL REFERENCES app_user(user_id),
    description VARCHAR(400),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE environment (
    environment_id BIGSERIAL PRIMARY KEY,
    environment_code VARCHAR(20) NOT NULL UNIQUE,
    environment_name VARCHAR(80) NOT NULL,
    risk_level VARCHAR(20) NOT NULL CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH'))
);

CREATE TABLE setting_category (
    category_id BIGSERIAL PRIMARY KEY,
    category_name VARCHAR(80) NOT NULL UNIQUE,
    category_description VARCHAR(300)
);

CREATE TABLE setting_definition (
    setting_id BIGSERIAL PRIMARY KEY,
    application_id BIGINT NOT NULL REFERENCES application(application_id) ON DELETE CASCADE,
    category_id BIGINT NOT NULL REFERENCES setting_category(category_id),
    setting_key VARCHAR(120) NOT NULL,
    display_name VARCHAR(160) NOT NULL,
    data_type VARCHAR(20) NOT NULL CHECK (data_type IN ('STRING', 'NUMBER', 'BOOLEAN', 'JSON', 'SECRET')),
    is_required BOOLEAN NOT NULL DEFAULT FALSE,
    default_value TEXT,
    validation_regex VARCHAR(240),
    help_text VARCHAR(400),
    created_by BIGINT NOT NULL REFERENCES app_user(user_id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (application_id, setting_key)
);

CREATE TABLE configuration_profile (
    profile_id BIGSERIAL PRIMARY KEY,
    application_id BIGINT NOT NULL REFERENCES application(application_id) ON DELETE CASCADE,
    environment_id BIGINT NOT NULL REFERENCES environment(environment_id),
    profile_name VARCHAR(120) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('DRAFT', 'APPROVED', 'DEPLOYED', 'ARCHIVED')),
    created_by BIGINT NOT NULL REFERENCES app_user(user_id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (application_id, environment_id, profile_name)
);

CREATE TABLE setting_value (
    value_id BIGSERIAL PRIMARY KEY,
    profile_id BIGINT NOT NULL REFERENCES configuration_profile(profile_id) ON DELETE CASCADE,
    setting_id BIGINT NOT NULL REFERENCES setting_definition(setting_id) ON DELETE CASCADE,
    setting_value TEXT NOT NULL,
    is_encrypted BOOLEAN NOT NULL DEFAULT FALSE,
    updated_by BIGINT NOT NULL REFERENCES app_user(user_id),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (profile_id, setting_id)
);

CREATE TABLE configuration_version (
    version_id BIGSERIAL PRIMARY KEY,
    profile_id BIGINT NOT NULL REFERENCES configuration_profile(profile_id) ON DELETE CASCADE,
    version_number INT NOT NULL,
    change_summary VARCHAR(400) NOT NULL,
    promoted_by BIGINT NOT NULL REFERENCES app_user(user_id),
    promoted_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (profile_id, version_number)
);

CREATE TABLE audit_log (
    audit_id BIGSERIAL PRIMARY KEY,
    actor_user_id BIGINT REFERENCES app_user(user_id),
    action_type VARCHAR(40) NOT NULL,
    entity_name VARCHAR(80) NOT NULL,
    entity_id BIGINT,
    old_value TEXT,
    new_value TEXT,
    source_ip VARCHAR(60),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_setting_definition_app ON setting_definition(application_id);
CREATE INDEX idx_setting_value_profile ON setting_value(profile_id);
CREATE INDEX idx_audit_log_created_at ON audit_log(created_at DESC);
