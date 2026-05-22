-- 修复已入库的中文乱码（UTF-8 被误存为 Latin1 时执行）
SET NAMES utf8mb4;
USE zjj_transfer;

UPDATE station SET name = '乡镇中心站A', address = 'XX镇中心路1号' WHERE id = 1;
UPDATE station SET name = '村级站B', address = 'XX村便民路8号' WHERE id = 2;
UPDATE station SET name = '村级站C', address = 'YY村供销社旁' WHERE id = 3;

UPDATE sys_user SET real_name = '中心站操作员' WHERE username = 'station_a';
UPDATE sys_user SET real_name = '村级站B操作员' WHERE username = 'station_b';
UPDATE sys_user SET real_name = '调度员张三' WHERE username = 'dispatcher';
UPDATE sys_user SET real_name = '系统管理员' WHERE username = 'admin';

-- 修正调拨单类型等字段（若存在乱码）
UPDATE transfer_order SET package_type = '日用品' WHERE package_type IS NOT NULL AND package_type NOT LIKE '%用%';
