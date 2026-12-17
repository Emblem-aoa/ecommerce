-- ============================================================
-- 电商系统编程实验作业（三）
-- 电商购物车与订单支付功能模块  建表脚本 + 测试数据
-- 数据库：ry-vue    端口：3307
-- ============================================================

USE `ry-vue`;

-- ------------------------------------------------------------
-- 订单主表 t_order
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_order`;
CREATE TABLE `t_order` (
    `id`               bigint        NOT NULL AUTO_INCREMENT COMMENT '自增主键',
    `order_no`         varchar(64)   NOT NULL COMMENT '业务订单号（雪花算法生成）',
    `user_id`          bigint        NOT NULL COMMENT '下单用户ID',
    `total_amount`     decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '订单总额',
    `pay_amount`       decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
    `status`           tinyint       NOT NULL DEFAULT 0 COMMENT '状态：0待支付 1已支付 2已发货 3已完成 4已取消',
    `pay_type`         varchar(20)   DEFAULT NULL COMMENT '支付方式：alipay/alipay_mock/balance',
    `pay_time`         datetime      DEFAULT NULL COMMENT '支付时间',
    `trade_no`         varchar(64)   DEFAULT NULL COMMENT '第三方交易号（支付宝 trade_no）',
    `receiver_name`    varchar(50)   DEFAULT NULL COMMENT '收货人姓名',
    `receiver_phone`   varchar(20)   DEFAULT NULL COMMENT '收货人电话',
    `receiver_address` varchar(255)  DEFAULT NULL COMMENT '收货地址',
    `created_at`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `updated_at`       datetime      NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单主表';

-- ------------------------------------------------------------
-- 订单明细表 t_order_item
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_order_item`;
CREATE TABLE `t_order_item` (
    `id`            bigint        NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_id`      bigint        NOT NULL COMMENT '订单主表ID',
    `order_no`      varchar(64)   NOT NULL COMMENT '订单号',
    `product_id`    bigint        NOT NULL COMMENT '商品ID',
    `product_name`  varchar(100)  DEFAULT NULL COMMENT '商品名称（下单快照）',
    `product_price` decimal(12,2) NOT NULL COMMENT '商品单价（下单快照）',
    `quantity`      int           NOT NULL COMMENT '购买数量',
    `total_price`   decimal(12,2) NOT NULL COMMENT '小计金额',
    PRIMARY KEY (`id`),
    KEY `idx_order_id` (`order_id`),
    KEY `idx_order_no` (`order_no`),
    KEY `idx_product_id` (`product_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- ------------------------------------------------------------
-- 支付回调日志表 t_pay_callback_log（回调幂等：先留痕、再处理）
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_pay_callback_log`;
CREATE TABLE `t_pay_callback_log` (
    `id`           bigint       NOT NULL AUTO_INCREMENT COMMENT '主键',
    `order_no`     varchar(64)  NOT NULL COMMENT '订单号',
    `trade_no`     varchar(64)  DEFAULT NULL COMMENT '第三方交易号',
    `trade_status` varchar(30)  DEFAULT NULL COMMENT '交易状态',
    `total_amount` decimal(12,2) NOT NULL DEFAULT 0.00 COMMENT '回调金额',
    `process_status` tinyint    NOT NULL DEFAULT 0 COMMENT '处理结果：0处理中 1成功 2失败',
    `error_msg`    varchar(255) DEFAULT NULL COMMENT '失败原因',
    `raw_params`   text         DEFAULT NULL COMMENT '原始回调参数',
    `created_at`   datetime     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`),
    KEY `idx_callback` (`order_no`, `trade_no`, `trade_status`),
    KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付回调日志表';

-- ------------------------------------------------------------
-- 测试数据：确保 t_product 里有库存 > 0 的商品（实验三库存扣减用到 stock 字段）
-- 若 t_product 表不存在，先执行 t_product.sql
-- ------------------------------------------------------------
COMMIT;
