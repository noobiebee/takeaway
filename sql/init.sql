-- 外卖项目数据库初始化脚本：用户端和商户端各一个独立数据库

-- ============ 用户端数据库 ============
CREATE DATABASE IF NOT EXISTS takeaway_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE takeaway_user;

CREATE TABLE IF NOT EXISTS `user` (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '用户名',
    password    VARCHAR(64)  NOT NULL COMMENT '密码（BCrypt 哈希，不是明文）',
    name        VARCHAR(50)  DEFAULT NULL COMMENT '姓名',
    phone       VARCHAR(20)  NOT NULL COMMENT '手机号（注册必填，可用于验证码登录）',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username),
    UNIQUE KEY uk_phone (phone)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

CREATE TABLE IF NOT EXISTS `orders` (
    id           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id      BIGINT         NOT NULL COMMENT '下单用户 id',
    username     VARCHAR(50)    NOT NULL COMMENT '下单用户名',
    total_amount DECIMAL(10, 2) NOT NULL COMMENT '订单总金额',
    status       TINYINT        NOT NULL DEFAULT 0 COMMENT '状态：0 待接单',
    create_time  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下单时间',
    PRIMARY KEY (id),
    KEY idx_user_id (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '订单表';

CREATE TABLE IF NOT EXISTS `order_item` (
    id        BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_id  BIGINT         NOT NULL COMMENT '订单 id',
    dish_id   BIGINT         NOT NULL COMMENT '菜品 id',
    dish_name VARCHAR(50)    NOT NULL COMMENT '菜品名称（下单时快照）',
    price     DECIMAL(10, 2) NOT NULL COMMENT '下单时单价',
    quantity  INT            NOT NULL COMMENT '数量',
    PRIMARY KEY (id),
    KEY idx_order_id (order_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '订单明细表';

-- ============ 商户端数据库 ============
CREATE DATABASE IF NOT EXISTS takeaway_merchant DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE takeaway_merchant;

CREATE TABLE IF NOT EXISTS `merchant` (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username    VARCHAR(50)  NOT NULL COMMENT '登录账号',
    password    VARCHAR(64)  NOT NULL COMMENT '密码（BCrypt 哈希，不是明文）',
    shop_name   VARCHAR(100) DEFAULT NULL COMMENT '店铺名称',
    phone       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商户表';

-- 菜品归商户所有，用户端菜单通过跨库查询读取
CREATE TABLE IF NOT EXISTS `dish` (
    id          BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    name        VARCHAR(50)    NOT NULL COMMENT '菜品名称',
    category    VARCHAR(20)    NOT NULL COMMENT '分类（招牌热菜/主食/小吃/饮品）',
    price       DECIMAL(10, 2) NOT NULL COMMENT '单价',
    description VARCHAR(200)   DEFAULT NULL COMMENT '简介',
    status      TINYINT        NOT NULL DEFAULT 1 COMMENT '状态：1 上架，0 下架',
    PRIMARY KEY (id),
    KEY idx_category (category)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '菜品表';

-- 示例菜品（重复执行不会重复插入）
INSERT INTO `dish` (name, category, price, description, status)
SELECT * FROM (
    SELECT '红烧肉' AS name, '招牌热菜' AS category, 38.00 AS price, '肥而不腻，入口即化' AS description, 1 AS status
    UNION ALL SELECT '宫保鸡丁', '招牌热菜', 28.00, '鸡肉鲜嫩，花生香脆', 1
    UNION ALL SELECT '鱼香肉丝', '招牌热菜', 26.00, '酸甜微辣，下饭首选', 1
    UNION ALL SELECT '番茄炒蛋', '招牌热菜', 18.00, '家常味道，酸甜可口', 1
    UNION ALL SELECT '米饭', '主食', 2.00, '东北大米，粒粒饱满', 1
    UNION ALL SELECT '蛋炒饭', '主食', 12.00, '粒粒分明，蛋香浓郁', 1
    UNION ALL SELECT '牛肉面', '主食', 20.00, '大块牛肉，汤头浓郁', 1
    UNION ALL SELECT '炸鸡翅', '小吃', 15.00, '外酥里嫩，一盒四只', 1
    UNION ALL SELECT '薯条', '小吃', 10.00, '金黄酥脆，配番茄酱', 1
    UNION ALL SELECT '可乐', '饮品', 5.00, '冰镇可口可乐 500ml', 1
    UNION ALL SELECT '柠檬茶', '饮品', 8.00, '现泡柠檬茶，清爽解腻', 1
    UNION ALL SELECT '矿泉水', '饮品', 3.00, '农夫山泉 550ml', 1
) AS seed
WHERE NOT EXISTS (SELECT 1 FROM `dish`);
