-- ============================================================
-- 校园实验室设备借用管理系统（课程设计版）
-- 建库脚本 schema.sql —— MySQL 8.x / 9.x，字符集 utf8mb4
--
-- 实体关系：
--   sys_user (1) ──── (N) borrow_record (N) ──── (1) equipment_item
--
-- 状态值速查：
--   sys_user.role            : ADMIN（管理员）/ STUDENT（学生）
--   equipment_item.item_status : IN_STOCK（在库可借）/ LENT（全部借出）/ FIXING（维修中）
--   borrow_record.record_status: WAITING（待审核）/ PASSED（已通过）/ DENIED（已驳回）
--                                FINISHED（已归还）/ LATE（逾期未还）
-- ============================================================

CREATE DATABASE IF NOT EXISTS lab_borrow_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE lab_borrow_db;

-- ------------------------------------------------------------
-- 1. 系统用户表 sys_user
--    与旧版差异：密码以 SHA-256 摘要存储（password_hash），不再明文
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `borrow_record`;
DROP TABLE IF EXISTS `equipment_item`;
DROP TABLE IF EXISTS `sys_user`;

CREATE TABLE `sys_user` (
    `id`            INT         NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`      VARCHAR(50) NOT NULL COMMENT '登录账号',
    `password_hash` CHAR(64)    NOT NULL COMMENT '密码的SHA-256十六进制摘要',
    `real_name`     VARCHAR(50) NOT NULL COMMENT '真实姓名',
    `role`          VARCHAR(10) NOT NULL DEFAULT 'STUDENT' COMMENT '角色：ADMIN=管理员，STUDENT=学生',
    `create_time`   DATETIME    NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- ------------------------------------------------------------
-- 2. 设备表 equipment_item
--    与旧版差异：增加 category（分类）、location（存放位置）两个维度
-- ------------------------------------------------------------
CREATE TABLE `equipment_item` (
    `id`          INT          NOT NULL AUTO_INCREMENT COMMENT '设备ID',
    `item_no`     VARCHAR(50)  NOT NULL COMMENT '设备编号（如 LB-A-001）',
    `item_name`   VARCHAR(100) NOT NULL COMMENT '设备名称',
    `category`    VARCHAR(50)  NOT NULL COMMENT '设备分类（电子仪器/计算机/多媒体/机械工具）',
    `location`    VARCHAR(100) NOT NULL COMMENT '存放位置（实验室房间号）',
    `total_qty`   INT          NOT NULL DEFAULT 1 COMMENT '可用库存数量',
    `item_status` VARCHAR(10)  NOT NULL DEFAULT 'IN_STOCK'
        COMMENT '状态：IN_STOCK=在库可借，LENT=全部借出，FIXING=维修中',
    `description` VARCHAR(500) DEFAULT NULL COMMENT '设备说明',
    `create_time` DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_item_no` (`item_no`),
    KEY `idx_category_status` (`category`, `item_status`) COMMENT '支撑按分类+状态筛选的列表查询'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备信息表';

-- ------------------------------------------------------------
-- 3. 借用记录表 borrow_record
--    与旧版差异：增加 purpose（借用用途）、audit_comment（审批意见），
--    申请时间命名 apply_time（旧版 borrow_time）
-- ------------------------------------------------------------
CREATE TABLE `borrow_record` (
    `id`                INT          NOT NULL AUTO_INCREMENT COMMENT '借用记录ID',
    `applicant_id`      INT          NOT NULL COMMENT '申请人ID（外键->sys_user.id）',
    `item_id`           INT          NOT NULL COMMENT '借用设备ID（外键->equipment_item.id）',
    `purpose`           VARCHAR(200) NOT NULL COMMENT '借用用途说明',
    `apply_time`        DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '申请时间',
    `plan_return_time`  DATETIME     NOT NULL COMMENT '预计归还时间',
    `actual_return_time` DATETIME    DEFAULT NULL COMMENT '实际归还时间',
    `record_status`     VARCHAR(10)  NOT NULL DEFAULT 'WAITING'
        COMMENT '状态：WAITING=待审核，PASSED=已通过，DENIED=已驳回，FINISHED=已归还，LATE=逾期未还',
    `audit_comment`     VARCHAR(255) DEFAULT NULL COMMENT '管理员审批意见（通过/驳回原因）',
    `create_time`       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '记录创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_record_applicant_item` (`applicant_id`, `item_id`) COMMENT '支撑"同一学生同一设备未完结申请"去重查询',
    KEY `idx_record_item` (`item_id`),
    KEY `idx_record_status` (`record_status`),
    CONSTRAINT `fk_record_applicant` FOREIGN KEY (`applicant_id`) REFERENCES `sys_user`(`id`),
    CONSTRAINT `fk_record_item`      FOREIGN KEY (`item_id`)      REFERENCES `equipment_item`(`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='设备借用记录表';
