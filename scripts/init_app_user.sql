-- =====================================
-- 运维App测试用户初始化脚本
-- 数据库: lkd_vms
-- 请在 Navicat / DBeaver / MySQL CLI 中执行
-- =====================================

-- 1. 先查看当前 tb_user 表中已有哪些用户
SELECT id, user_name, login_name, mobile, role_code FROM tb_user;

-- 2. 插入一个运维测试用户（密码: 123456，BCrypt加密）
--    如果手机号 13700000005 要用，先确认没重复
INSERT INTO tb_user (role_id, role_code, user_name, login_name, password, mobile, region_id, region_name, image, status)
VALUES (1, 'EMP', '运维测试', 'yunwei001', '$2a$10$QDJinsl85qdPgI7XRCaTyuJOMUCJQ8hB6I6ZUsnk0AuPx0m87O./S', '13700000005', NULL, NULL, NULL, 1);

-- 3. 验证插入结果
SELECT id, user_name, login_name, mobile, role_code FROM tb_user WHERE mobile = '13700000005';
