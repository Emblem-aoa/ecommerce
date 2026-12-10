USE `ry-vue`;

-- 商品表
CREATE TABLE `t_product` (
    `id` bigint NOT NULL AUTO_INCREMENT COMMENT '商品ID',
    `name` varchar(100) NOT NULL COMMENT '商品名称',
    `price` decimal(10,2) DEFAULT NULL COMMENT '商品价格',
    `stock` int DEFAULT 0 COMMENT '库存数量',
    `category_id` bigint DEFAULT NULL COMMENT '分类ID',
    `image_url` varchar(255) DEFAULT NULL COMMENT '商品图片地址',
    `description` text COMMENT '商品描述',
    `status` tinyint DEFAULT 1 COMMENT '状态：1上架，0下架',
    `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

-- 测试数据：3条上架、2条下架，价格和创建时间交错分布
INSERT INTO `t_product`
(`name`, `price`, `stock`, `category_id`, `image_url`, `description`, `status`, `create_time`)
VALUES
('无线鼠标', 99.00, 100, 1, '/product/mouse.jpg', '2.4G无线连接，适合日常办公', 1, '2026-01-10 09:00:00'),
('机械键盘', 299.00, 50, 1, '/product/keyboard.jpg', '有线机械键盘，适合游戏和编程', 1, '2026-03-15 10:30:00'),
('保温杯', 59.00, 200, 2, '/product/cup.jpg', '不锈钢保温杯，容量500毫升', 1, '2026-05-20 14:00:00'),
('旧款无线鼠标', 39.00, 0, 1, '/product/old-mouse.jpg', '旧款商品，已下架', 0, '2025-11-01 08:00:00'),
('复古机械键盘', 399.00, 10, 1, '/product/retro-keyboard.jpg', '复古配色商品，已下架', 0, '2026-06-25 16:40:00');