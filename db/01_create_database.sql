-- 小店账本：建库与专用账号初始化脚本
-- 适用数据库：MySQL 5.7.6+ / MySQL 8.0+（项目验证环境为 MySQL 9.7）
--
-- 方式一（推荐）：在仓库根目录执行 db/init.sh，脚本会把下面的 CHANGE_ME
-- 替换成 SHOP_DB_PASSWORD 指定的密码，然后依次建库、建表、导入演示数据。
--
-- 方式二（手工执行）：
--   1. 把本文件中的 CHANGE_ME（共四处）改成同一个应用数据库密码；
--   2. 执行：mysql -uroot -p < db/01_create_database.sql
--   3. 执行：mysql -uroot -p shop_ledger < db/02_schema.sql
--   4. 可选：执行：mysql -uroot -p shop_ledger < db/03_init_data.sql
--
-- 本脚本不会删除已有数据库或已有数据。

CREATE DATABASE IF NOT EXISTS shop_ledger
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

-- 专用账号，不使用 root 连接业务系统
CREATE USER IF NOT EXISTS 'shop_ledger_app'@'localhost' IDENTIFIED BY 'CHANGE_ME';
ALTER USER 'shop_ledger_app'@'localhost' IDENTIFIED BY 'CHANGE_ME';
CREATE USER IF NOT EXISTS 'shop_ledger_app'@'127.0.0.1' IDENTIFIED BY 'CHANGE_ME';
ALTER USER 'shop_ledger_app'@'127.0.0.1' IDENTIFIED BY 'CHANGE_ME';

GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON shop_ledger.* TO 'shop_ledger_app'@'localhost';
GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, ALTER, INDEX, REFERENCES ON shop_ledger.* TO 'shop_ledger_app'@'127.0.0.1';
FLUSH PRIVILEGES;
