-- S3/阿里云 OSS 存储配置：更新 app_config
-- 使用前请把下面的占位符改成你的实际值，并在 playedu 库中执行。

USE playedu;

-- ========== 方式一：仅 UPDATE（仅当表中已有这 5 条记录时使用）==========
/*
UPDATE app_config SET key_value = '请替换为你的AccessKey ID'   WHERE key_name = 's3.access_key';
UPDATE app_config SET key_value = '请替换为你的AccessKey Secret' WHERE key_name = 's3.secret_key';
UPDATE app_config SET key_value = 'exam-pater'                  WHERE key_name = 's3.bucket';
UPDATE app_config SET key_value = 'oss-cn-hangzhou'             WHERE key_name = 's3.region';
UPDATE app_config SET key_value = 'https://oss-cn-hangzhou.aliyuncs.com' WHERE key_name = 's3.endpoint';
*/

-- ========== 方式二：INSERT ... ON DUPLICATE KEY UPDATE（无记录则插入，有则更新）==========
-- AccessKey
INSERT INTO app_config (group_name, name, sort, field_type, key_name, key_value, is_hidden, is_private, created_at)
VALUES ('S3存储', 'AccessKey', 10, 'text', 's3.access_key', '请替换为你的AccessKey ID', 0, 0, NOW())
ON DUPLICATE KEY UPDATE key_value = VALUES(key_value);

-- SecretKey（is_private=1 表示私密，列表接口会脱敏）
INSERT INTO app_config (group_name, name, sort, field_type, key_name, key_value, is_hidden, is_private, created_at)
VALUES ('S3存储', 'SecretKey', 20, 'text', 's3.secret_key', '请替换为你的AccessKey Secret', 0, 1, NOW())
ON DUPLICATE KEY UPDATE key_value = VALUES(key_value);

-- Bucket
INSERT INTO app_config (group_name, name, sort, field_type, key_name, key_value, is_hidden, is_private, created_at)
VALUES ('S3存储', 'Bucket', 30, 'text', 's3.bucket', 'exam-pater', 0, 0, NOW())
ON DUPLICATE KEY UPDATE key_value = VALUES(key_value);

-- Region
INSERT INTO app_config (group_name, name, sort, field_type, key_name, key_value, is_hidden, is_private, created_at)
VALUES ('S3存储', 'Region', 35, 'text', 's3.region', 'oss-cn-hangzhou', 0, 0, NOW())
ON DUPLICATE KEY UPDATE key_value = VALUES(key_value);

-- Endpoint（必须带 https://）
INSERT INTO app_config (group_name, name, sort, field_type, key_name, key_value, is_hidden, is_private, created_at)
VALUES ('S3存储', 'Endpoint', 40, 'text', 's3.endpoint', 'https://oss-cn-hangzhou.aliyuncs.com', 0, 0, NOW())
ON DUPLICATE KEY UPDATE key_value = VALUES(key_value);
