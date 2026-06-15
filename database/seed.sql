INSERT INTO app_user (full_name, email, role) VALUES
('Aarav Sharma', 'admin@configui.local', 'ADMIN'),
('Maya Iyer', 'manager@configui.local', 'CONFIG_MANAGER'),
('Rohan Mehta', 'viewer@configui.local', 'VIEWER');

INSERT INTO application (app_code, app_name, owner_user_id, description) VALUES
('BILLING', 'Billing Service', 1, 'Payment and invoice configuration'),
('NOTIFY', 'Notification Hub', 2, 'Email, SMS, and push delivery settings');

INSERT INTO environment (environment_code, environment_name, risk_level) VALUES
('DEV', 'Development', 'LOW'),
('QA', 'Quality Assurance', 'MEDIUM'),
('PROD', 'Production', 'HIGH');

INSERT INTO setting_category (category_name, category_description) VALUES
('Security', 'Authentication, authorization, and secret rotation'),
('Performance', 'Caching, limits, throttling, and timeouts'),
('Integrations', 'External service URLs and provider configuration');

INSERT INTO setting_definition
(application_id, category_id, setting_key, display_name, data_type, is_required, default_value, validation_regex, help_text, created_by)
VALUES
(1, 1, 'jwt.expiry.minutes', 'JWT Expiry Minutes', 'NUMBER', TRUE, '45', '^[0-9]+$', 'Controls session validity for billing admins.', 1),
(1, 2, 'invoice.batch.size', 'Invoice Batch Size', 'NUMBER', TRUE, '500', '^[0-9]+$', 'Maximum invoices processed in a worker batch.', 1),
(1, 3, 'payment.gateway.url', 'Payment Gateway URL', 'STRING', TRUE, 'https://sandbox.payments.local', '^https?://.+', 'Payment provider endpoint.', 1),
(2, 2, 'sms.retry.count', 'SMS Retry Count', 'NUMBER', TRUE, '3', '^[0-9]+$', 'Number of retry attempts for failed SMS delivery.', 2),
(2, 3, 'email.provider.api_key', 'Email Provider API Key', 'SECRET', TRUE, 'masked', NULL, 'Stored as encrypted value in production.', 2);

INSERT INTO configuration_profile
(application_id, environment_id, profile_name, status, created_by)
VALUES
(1, 1, 'Billing DEV Active', 'DRAFT', 1),
(1, 3, 'Billing PROD Stable', 'DEPLOYED', 1),
(2, 2, 'Notify QA Candidate', 'APPROVED', 2);

INSERT INTO setting_value
(profile_id, setting_id, setting_value, is_encrypted, updated_by)
VALUES
(1, 1, '60', FALSE, 1),
(1, 2, '250', FALSE, 1),
(1, 3, 'https://sandbox.payments.local', FALSE, 1),
(2, 1, '30', FALSE, 1),
(2, 2, '1000', FALSE, 1),
(2, 3, 'https://payments.company.com', FALSE, 1),
(3, 4, '5', FALSE, 2),
(3, 5, '********', TRUE, 2);

INSERT INTO configuration_version
(profile_id, version_number, change_summary, promoted_by)
VALUES
(2, 1, 'Initial production release with hardened timeout and gateway URL.', 1),
(3, 1, 'QA candidate with increased SMS retry count.', 2);

INSERT INTO audit_log
(actor_user_id, action_type, entity_name, entity_id, old_value, new_value, source_ip)
VALUES
(1, 'CREATE', 'configuration_profile', 2, NULL, 'Billing PROD Stable', '127.0.0.1'),
(2, 'UPDATE', 'setting_value', 7, '3', '5', '127.0.0.1');
