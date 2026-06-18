-- 已经建立 travel_ai 数据库时执行本升级脚本。
-- 如果重新执行完整 travel_ai.sql，则不需要执行本文件。
USE travel_ai;
ALTER TABLE `ai_chat`
  ADD COLUMN `provider_name` VARCHAR(20) NOT NULL DEFAULT 'deepseek'
  AFTER `call_status`;
