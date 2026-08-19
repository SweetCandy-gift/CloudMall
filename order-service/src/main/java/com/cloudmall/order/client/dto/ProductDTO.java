package com.cloudmall.order.client.dto;

import java.math.BigDecimal;

/**
 * 订单服务读取的商品远程 DTO，只保留创建订单所需字段。
 */
public record ProductDTO(
        Long id,
        String name,
        BigDecimal price,
        Integer stock,
        Integer status) {
}
