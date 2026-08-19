-- 订单服务独占 cloudmall_order，只通过 API 获取用户与商品信息，不跨库查询。
CREATE DATABASE IF NOT EXISTS cloudmall_order
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE cloudmall_order;

CREATE TABLE IF NOT EXISTS orders (
    id BIGINT NOT NULL AUTO_INCREMENT COMMENT '订单主键',
    order_no VARCHAR(32) NOT NULL COMMENT '订单编号',
    user_id BIGINT NOT NULL COMMENT '用户标识',
    product_id BIGINT NOT NULL COMMENT '商品标识',
    product_name VARCHAR(100) NOT NULL COMMENT '下单时商品名称快照',
    price DECIMAL(10, 2) NOT NULL COMMENT '下单时商品单价快照',
    quantity INT NOT NULL COMMENT '购买数量',
    total_amount DECIMAL(12, 2) NOT NULL COMMENT '订单总金额',
    status TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-已创建',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_orders_order_no (order_no),
    KEY idx_orders_user_id (user_id),
    KEY idx_orders_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='订单表';
