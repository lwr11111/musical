-- ============================================================
-- 智慧商品信息管理系统 - 数据库初始化脚本
-- 执行方式：MySQL 命令行或 Navicat 中执行 source smartshop.sql
-- ============================================================

-- 1. 创建数据库（如已存在则跳过）
CREATE DATABASE IF NOT EXISTS smartshop_dev
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_general_ci;

USE smartshop_dev;

-- ============================================================
-- 2. 创建五张表
-- ============================================================

-- ----------------------------
-- 表1：t_user 用户表
-- ----------------------------
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT  COMMENT '用户ID',
    username    VARCHAR(50)  NOT NULL                 COMMENT '用户名',
    password    VARCHAR(200) NOT NULL                 COMMENT '密码（BCrypt加密）',
    email       VARCHAR(100) DEFAULT NULL             COMMENT '邮箱',
    phone       VARCHAR(20)  DEFAULT NULL             COMMENT '手机号',
    status      TINYINT      DEFAULT 1               COMMENT '状态：1-启用 0-禁用',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ----------------------------
-- 表2：t_role 角色表
-- ----------------------------
DROP TABLE IF EXISTS t_role;
CREATE TABLE t_role (
    id          BIGINT      NOT NULL AUTO_INCREMENT COMMENT '角色ID',
    role_name   VARCHAR(50) NOT NULL                COMMENT '角色名称（如 ROLE_admin, ROLE_user）',
    role_desc   VARCHAR(100) DEFAULT NULL           COMMENT '角色描述',
    PRIMARY KEY (id),
    UNIQUE KEY uk_role_name (role_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

-- ----------------------------
-- 表3：t_user_role 用户-角色关联表
-- ----------------------------
DROP TABLE IF EXISTS t_user_role;
CREATE TABLE t_user_role (
    id      BIGINT NOT NULL AUTO_INCREMENT COMMENT '关联ID',
    user_id BIGINT NOT NULL                COMMENT '用户ID',
    role_id BIGINT NOT NULL                COMMENT '角色ID',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_role (user_id, role_id),
    KEY idx_user_id (user_id),
    KEY idx_role_id (role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户-角色关联表';

-- ----------------------------
-- 表4：category 商品分类表
-- ----------------------------
DROP TABLE IF EXISTS category;
CREATE TABLE category (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '分类ID',
    name        VARCHAR(50)  NOT NULL                COMMENT '分类名称',
    description VARCHAR(200) DEFAULT NULL            COMMENT '分类描述',
    create_time DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- ----------------------------
-- 表5：product 商品表
-- ----------------------------
DROP TABLE IF EXISTS product;
CREATE TABLE product (
    id          BIGINT        NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    name        VARCHAR(100)  NOT NULL                COMMENT '商品名称',
    price       DECIMAL(10,2) NOT NULL DEFAULT 0.00   COMMENT '商品价格',
    stock       INT           NOT NULL DEFAULT 0      COMMENT '库存数量',
    category_id BIGINT        NOT NULL                COMMENT '所属分类ID',
    description VARCHAR(500)  DEFAULT NULL            COMMENT '商品描述',
    image       VARCHAR(200)  DEFAULT NULL            COMMENT '商品图片URL',
    create_time DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    KEY idx_category_id (category_id),
    KEY idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- ============================================================
-- 3. 初始化测试数据
-- ============================================================

-- ----------------------------
-- 角色数据
-- ----------------------------
INSERT INTO t_role (id, role_name, role_desc) VALUES
(1, 'ROLE_admin', '系统管理员，拥有全部权限'),
(2, 'ROLE_user',  '普通用户，仅可浏览商品');

-- ----------------------------
-- 用户数据
-- 密码均为 123456 的 BCrypt 加密值
-- 生成方式：new BCryptPasswordEncoder().encode("123456")
-- ----------------------------
INSERT INTO t_user (id, username, password, email, phone, status) VALUES
(1, 'admin', '$2a$10$EblZqNptyYvcANL4uVbFcuFUZAl5yX9a4aXzPAzXyn7VQKaBkBFjm', 'admin@smartshop.com', '13800000001', 1),
(2, 'user',  '$2a$10$EblZqNptyYvcANL4uVbFcuFUZAl5yX9a4aXzPAzXyn7VQKaBkBFjm', 'user@smartshop.com',  '13800000002', 1),
(3, 'zhangsan', '$2a$10$EblZqNptyYvcANL4uVbFcuFUZAl5yX9a4aXzPAzXyn7VQKaBkBFjm', 'zhangsan@qq.com', '13800000003', 1);

-- ----------------------------
-- 用户角色关联
-- admin → ROLE_admin
-- user / zhangsan → ROLE_user
-- ----------------------------
INSERT INTO t_user_role (user_id, role_id) VALUES
(1, 1),   -- admin 拥有管理员角色
(2, 2),   -- user 拥有普通用户角色
(3, 2);   -- zhangsan 拥有普通用户角色

-- ----------------------------
-- 分类数据
-- ----------------------------
INSERT INTO category (id, name, description) VALUES
(1, '电子产品', '手机、电脑、平板等电子设备'),
(2, '家居生活', '家具、厨具、日用品等'),
(3, '服装鞋帽', '男装、女装、童装及鞋帽配饰'),
(4, '图书教育', '教材、小说、工具书等'),
(5, '食品饮料', '零食、饮料、生鲜食材等');

-- ----------------------------
-- 商品数据（共 25 条，方便测试分页功能）
-- ----------------------------
INSERT INTO product (id, name, price, stock, category_id, description) VALUES
-- 电子产品（category_id=1）
(1,  '华为Mate 60 Pro',        6999.00,  50, 1, '华为最新旗舰手机，卫星通信'),
(2,  'iPhone 15 Pro Max',      8999.00,  30, 1, '苹果旗舰手机，A17 Pro芯片'),
(3,  'MacBook Pro 14英寸',    14999.00,  15, 1, 'M3 Pro芯片，18GB内存'),
(4,  'Sony WH-1000XM5 耳机',  2499.00, 100, 1, '顶级降噪蓝牙耳机'),
(5,  'iPad Air 2024',         4799.00,  40, 1, 'M2芯片平板电脑'),
-- 家居生活（category_id=2）
(6,  '北欧简约沙发',          3299.00,  20, 2, '三人位布艺沙发，灰色'),
(7,  '智能扫地机器人',        1999.00,  60, 2, '激光导航，自动回充'),
(8,  '不锈钢炒锅套装',         399.00, 200, 2, '五件套不粘锅'),
(9,  '记忆棉枕头',             159.00, 300, 2, '护颈椎慢回弹'),
(10, '落地台灯',               299.00, 150, 2, 'LED护眼阅读灯'),
-- 服装鞋帽（category_id=3）
(11, '男士商务衬衫',           259.00, 200, 3, '免烫修身白衬衫'),
(12, '女士连衣裙',             399.00, 120, 3, '夏季碎花收腰裙'),
(13, '运动跑鞋',               599.00, 180, 3, '透气减震专业跑鞋'),
(14, '儿童羽绒服',             499.00,  80, 3, '加厚保暖连帽外套'),
(15, '遮阳帽',                  89.00, 400, 3, '大檐防晒渔夫帽'),
-- 图书教育（category_id=4）
(16, 'Java编程思想',           108.00, 100, 4, 'Bruce Eckel经典著作'),
(17, 'Spring Boot实战',         79.00, 150, 4, 'Spring Boot 2.x开发指南'),
(18, '算法导论',               128.00,  80, 4, '计算机科学经典教材'),
(19, '百年孤独',                55.00, 200, 4, '马尔克斯文学巨著'),
(20, '高等数学第七版',          62.00, 120, 4, '大学数学教材'),
-- 食品饮料（category_id=5）
(21, '云南普洱茶饼',           299.00,  60, 5, '357g古树生茶'),
(22, '进口咖啡豆',             149.00,  90, 5, '哥伦比亚阿拉比卡'),
(23, '坚果大礼包',             128.00, 180, 5, '每日坚果混合装'),
(24, '纯牛奶整箱',              69.00, 300, 5, '250ml×24盒'),
(25, '橄榄油礼盒',             258.00,  50, 5, '特级初榨500ml×2');

-- ============================================================
-- 执行完毕提示
-- ============================================================
SELECT '✅ 数据库初始化完成！共创建 5 张表，插入测试数据。' AS result;
SELECT COUNT(*) AS 用户数 FROM t_user;
SELECT COUNT(*) AS 角色数 FROM t_role;
SELECT COUNT(*) AS 分类数 FROM category;
SELECT COUNT(*) AS 商品数 FROM product;
