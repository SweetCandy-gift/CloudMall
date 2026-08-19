package com.cloudmall.order.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单响应 VO，包含创建订单时固化的商品名称与成交价格。
 */
public record OrderVO(
        Long id,
        String orderNo,
        Long userId,
        Long productId,
        String productName,
        BigDecimal price,
        Integer quantity,
        BigDecimal totalAmount,
        Integer status,
        LocalDateTime createTime,
        LocalDateTime updateTime) {
}
