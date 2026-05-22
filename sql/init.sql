-- 快递站点间无人车包裹分发汇聚管理系统 - 数据库初始化
CREATE DATABASE IF NOT EXISTS zjj_transfer DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE zjj_transfer;
SET NAMES utf8mb4;

-- 站点
CREATE TABLE station (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    address VARCHAR(255),
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 用户
CREATE TABLE sys_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    real_name VARCHAR(50),
    role VARCHAR(20) NOT NULL COMMENT 'STATION/DISPATCH/ADMIN',
    station_id BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (station_id) REFERENCES station(id)
);

-- 无人车
CREATE TABLE vehicle (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    code VARCHAR(50) NOT NULL UNIQUE,
    load_capacity DECIMAL(10, 2) DEFAULT 50,
    status VARCHAR(20) NOT NULL DEFAULT 'IDLE' COMMENT 'IDLE/TRANSPORT/MAINTENANCE',
    latitude DECIMAL(10, 7),
    longitude DECIMAL(10, 7),
    current_task_id BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- 调拨单
CREATE TABLE transfer_order (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_no VARCHAR(32) NOT NULL UNIQUE,
    from_station_id BIGINT NOT NULL,
    to_station_id BIGINT NOT NULL,
    package_count INT NOT NULL DEFAULT 0,
    package_type VARCHAR(50),
    remark VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING_ASSIGN',
    sign_token VARCHAR(64) UNIQUE,
    creator_id BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (from_station_id) REFERENCES station(id),
    FOREIGN KEY (to_station_id) REFERENCES station(id)
);

-- 包裹明细
CREATE TABLE package_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    barcode VARCHAR(64),
    package_type VARCHAR(50),
    weight DECIMAL(10, 2),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES transfer_order(id) ON DELETE CASCADE
);

-- 运输任务
CREATE TABLE transport_task (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL UNIQUE,
    vehicle_id BIGINT NOT NULL,
    planned_departure DATETIME,
    actual_departure DATETIME,
    actual_arrival DATETIME,
    package_status VARCHAR(20) DEFAULT 'NORMAL' COMMENT 'NORMAL/ALARM',
    progress DECIMAL(5, 4) DEFAULT 0,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES transfer_order(id),
    FOREIGN KEY (vehicle_id) REFERENCES vehicle(id)
);

-- 轨迹点
CREATE TABLE trajectory_point (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    task_id BIGINT NOT NULL,
    latitude DECIMAL(10, 7) NOT NULL,
    longitude DECIMAL(10, 7) NOT NULL,
    speed DECIMAL(6, 2) DEFAULT 0,
    recorded_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_task_time (task_id, recorded_at),
    FOREIGN KEY (task_id) REFERENCES transport_task(id) ON DELETE CASCADE
);

-- 签收记录
CREATE TABLE sign_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL UNIQUE,
    signer_id BIGINT,
    sign_method VARCHAR(20) DEFAULT 'SCAN',
    has_exception TINYINT(1) DEFAULT 0,
    remark VARCHAR(500),
    signed_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES transfer_order(id)
);

-- 状态变更日志
CREATE TABLE order_status_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    from_status VARCHAR(20),
    to_status VARCHAR(20) NOT NULL,
    operator_id BIGINT,
    remark VARCHAR(255),
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_order (order_id),
    FOREIGN KEY (order_id) REFERENCES transfer_order(id) ON DELETE CASCADE
);

-- 错发/异常登记
CREATE TABLE error_report (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    order_id BIGINT NOT NULL,
    error_type VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    reporter_id BIGINT,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES transfer_order(id)
);

-- ========== 演示数据 ==========
INSERT INTO station (name, address, latitude, longitude) VALUES
('乡镇中心站A', 'XX镇中心路1号', 30.5728000, 114.3055000),
('村级站B', 'XX村便民路8号', 30.5850000, 114.3200000),
('村级站C', 'YY村供销社旁', 30.5600000, 114.2900000);

-- 密码均为 123456 (BCrypt)
INSERT INTO sys_user (username, password, real_name, role, station_id) VALUES
('station_a', '$2a$10$j7tKEC//5Dg4Wn/pdYX28eMq8E3uDH3Jg9QFix6nq4YV22SePD2wG', '中心站操作员', 'STATION', 1),
('station_b', '$2a$10$j7tKEC//5Dg4Wn/pdYX28eMq8E3uDH3Jg9QFix6nq4YV22SePD2wG', '村级站B操作员', 'STATION', 2),
('dispatcher', '$2a$10$j7tKEC//5Dg4Wn/pdYX28eMq8E3uDH3Jg9QFix6nq4YV22SePD2wG', '调度员张三', 'DISPATCH', NULL),
('admin', '$2a$10$j7tKEC//5Dg4Wn/pdYX28eMq8E3uDH3Jg9QFix6nq4YV22SePD2wG', '系统管理员', 'ADMIN', NULL);

INSERT INTO vehicle (code, load_capacity, status, latitude, longitude) VALUES
('UAV-001', 80.00, 'IDLE', 30.5728000, 114.3055000),
('UAV-002', 60.00, 'IDLE', 30.5728000, 114.3055000);
