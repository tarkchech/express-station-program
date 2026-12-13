-- 创建数据库（如果不存在），并指定字符集为 utf8mb4（支持中文和表情符号）
CREATE DATABASE IF NOT EXISTS express_station DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- 切换到该数据库
USE express_station;

-- 创建包裹表
CREATE TABLE IF NOT EXISTS packages (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    tracking_number VARCHAR(50) UNIQUE NOT NULL COMMENT '快递单号',
    phone VARCHAR(20) COMMENT '收件人手机号',
    status VARCHAR(20) DEFAULT 'stored' COMMENT '状态：stored(在库) / picked up(已取件)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '入库时间',
    outbound_time DATETIME DEFAULT NULL COMMENT '出库时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='包裹信息表';

-- 创建管理员表
CREATE TABLE IF NOT EXISTS admins (
    id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    admin_no VARCHAR(20) UNIQUE NOT NULL COMMENT '管理员账号',
    password VARCHAR(50) NOT NULL COMMENT '管理员密码'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='管理员信息表';

-- 插入默认的管理员账号
INSERT INTO admins (admin_no, password) VALUES ('admin001', '123456');