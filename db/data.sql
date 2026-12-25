-- ============================================================
-- 初始化数据脚本 data.sql —— 在 schema.sql 之后执行
--
-- 演示账号（密码均为 123456，存储为 SHA-256 摘要）：
--   admin   / 123456  （管理员）
--   student / 123456  （学生）
--
-- 状态取值约定：本脚本 item_status / record_status / role 全部使用枚举字符串
--   （IN_STOCK/LENT/FIXING、WAITING/PASSED/DENIED/FINISHED/LATE、ADMIN/STUDENT），
--   与 schema.sql 列注释及实体状态常量一致，不使用数值状态码。
-- ============================================================
USE lab_borrow_db;

-- SHA-256('123456') =
-- 8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92
INSERT INTO `sys_user` (`username`, `password_hash`, `real_name`, `role`) VALUES
('admin',   '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '系统管理员', 'ADMIN'),
('student', '8d969eef6ecad3c29a3a629280e686cf0c3f5d5a86aff3ca12020c923adc6c92', '刘启航',     'STUDENT');

-- 设备初稿数据：覆盖 4 个分类、3 种状态
INSERT INTO `equipment_item` (`item_no`, `item_name`, `category`, `location`, `total_qty`, `item_status`, `description`) VALUES
('LB-A-001', '数字示波器',     '电子仪器', '实验楼A区301', 4, 'IN_STOCK', '100MHz 双通道数字存储示波器'),
('LB-A-002', '函数信号发生器', '电子仪器', '实验楼A区301', 3, 'IN_STOCK', '25MHz 函数信号发生器'),
('LB-A-003', '直流稳压电源',   '电子仪器', '实验楼A区302', 0, 'LENT',     '0-30V 可调直流稳压电源，全部借出'),
('LB-B-001', '开发笔记本',     '计算机',   '实验楼B区105', 3, 'IN_STOCK', '预装开发环境的笔记本电脑'),
('LB-B-002', '树莓派套件',     '计算机',   '实验楼B区105', 5, 'IN_STOCK', '树莓派4B 开发套件，含配件盒'),
('LB-C-001', '便携投影仪',     '多媒体',   '实验楼C区201', 2, 'IN_STOCK', '教室演示用便携投影仪'),
('LB-C-002', '激光翻页笔',     '多媒体',   '实验楼C区201', 0, 'LENT',     '演讲翻页激光笔，全部借出'),
('LB-D-001', '电动螺丝刀套装', '机械工具', '实验楼D区108', 4, 'IN_STOCK', '含批头组套的电动螺丝刀'),
('LB-D-002', '数字万用表',     '机械工具', '实验楼D区108', 2, 'FIXING',   '两台送检校准中，暂停外借');

-- 借用记录示例：覆盖 5 种状态（含逾期与审批意见）
INSERT INTO `borrow_record`
(`applicant_id`, `item_id`, `purpose`, `apply_time`, `plan_return_time`, `record_status`, `audit_comment`) VALUES
(2, 1, '电子实训课波形观测作业', DATE_SUB(NOW(), INTERVAL 9 DAY), DATE_SUB(NOW(), INTERVAL 3 DAY),
 'LATE',   '同意，请按时归还'),
(2, 3, '课程设计电路调试',       DATE_SUB(NOW(), INTERVAL 4 DAY), DATE_ADD(NOW(), INTERVAL 4 DAY),
 'PASSED', '注意电源使用安全'),
(2, 6, '班级汇报演示',           DATE_SUB(NOW(), INTERVAL 6 DAY), DATE_SUB(NOW(), INTERVAL 5 DAY),
 'FINISHED', NULL),
(2, 7, '社团活动投影',           DATE_SUB(NOW(), INTERVAL 2 DAY), DATE_ADD(NOW(), INTERVAL 1 DAY),
 'WAITING', NULL),
(2, 5, '嵌入式课程设计开发',     DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_ADD(NOW(), INTERVAL 10 DAY),
 'DENIED', '该套件数量有限，优先保障毕业班使用');
