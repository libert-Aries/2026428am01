CREATE DATABASE IF NOT EXISTS hotel_db DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE hotel_db;

CREATE TABLE IF NOT EXISTS room (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    room_number VARCHAR(20) NOT NULL COMMENT '房间号',
    room_type VARCHAR(50) NOT NULL COMMENT '房间类型',
    price DECIMAL(10, 2) NOT NULL COMMENT '价格',
    floor INT NOT NULL COMMENT '楼层',
    status VARCHAR(20) DEFAULT '空闲' COMMENT '状态',
    description VARCHAR(500) COMMENT '描述',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志',
    UNIQUE KEY uk_room_number (room_number),
    KEY idx_room_type (room_type),
    KEY idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='房间表';

INSERT INTO room (room_number, room_type, price, floor, status, description) VALUES
('101', '标准间', 198.00, 1, '空闲', '标准间，双床，免费WiFi，独立卫浴'),
('102', '标准间', 198.00, 1, '已入住', '标准间，双床，免费WiFi，独立卫浴'),
('201', '大床房', 298.00, 2, '空闲', '大床房，1.8米大床，免费WiFi，独立卫浴，迷你吧'),
('202', '大床房', 298.00, 2, '空闲', '大床房，1.8米大床，免费WiFi，独立卫浴，迷你吧'),
('301', '套房', 498.00, 3, '空闲', '豪华套房，客厅+卧室，免费WiFi，独立卫浴，迷你吧，浴缸');

CREATE TABLE IF NOT EXISTS reservation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    reservation_no VARCHAR(32) NOT NULL COMMENT '预约编号',
    room_id BIGINT NOT NULL COMMENT '房间ID',
    customer_name VARCHAR(50) NOT NULL COMMENT '客户姓名',
    customer_phone VARCHAR(20) NOT NULL COMMENT '客户电话',
    check_in_date DATE NOT NULL COMMENT '入住日期',
    check_out_date DATE NOT NULL COMMENT '退房日期',
    deposit DECIMAL(10, 2) NOT NULL COMMENT '押金',
    status VARCHAR(20) DEFAULT '已预约' COMMENT '状态',
    remark VARCHAR(500) COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT DEFAULT 0 COMMENT '逻辑删除标志',
    UNIQUE KEY uk_reservation_no (reservation_no),
    KEY idx_room_id (room_id),
    KEY idx_customer_phone (customer_phone),
    KEY idx_status (status),
    KEY idx_check_in_date (check_in_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='预约表';

CREATE TABLE IF NOT EXISTS change_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    record_no VARCHAR(32) NOT NULL COMMENT '记录编号',
    change_type VARCHAR(20) NOT NULL COMMENT '变更类型',
    src_reservation_id BIGINT COMMENT '源预约ID',
    src_room_id BIGINT COMMENT '源房间ID',
    src_customer_name VARCHAR(50) COMMENT '源客户姓名',
    src_customer_phone VARCHAR(20) COMMENT '源客户电话',
    target_reservation_id BIGINT COMMENT '目标预约ID',
    target_room_id BIGINT COMMENT '目标房间ID',
    target_customer_name VARCHAR(50) COMMENT '目标客户姓名',
    target_customer_phone VARCHAR(20) COMMENT '目标客户电话',
    old_customer_name VARCHAR(50) COMMENT '原客户姓名',
    old_customer_phone VARCHAR(20) COMMENT '原客户电话',
    new_customer_name VARCHAR(50) COMMENT '新客户姓名',
    new_customer_phone VARCHAR(20) COMMENT '新客户电话',
    old_deposit DECIMAL(10, 2) COMMENT '原押金',
    new_deposit DECIMAL(10, 2) COMMENT '新押金',
    reason VARCHAR(500) NOT NULL COMMENT '变更原因',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    operator_id BIGINT COMMENT '操作人ID',
    operator_name VARCHAR(50) COMMENT '操作人姓名',
    UNIQUE KEY uk_record_no (record_no),
    KEY idx_change_type (change_type),
    KEY idx_src_reservation_id (src_reservation_id),
    KEY idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='变更记录表';
