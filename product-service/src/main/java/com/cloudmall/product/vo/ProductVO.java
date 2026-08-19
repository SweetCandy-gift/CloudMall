package com.cloudmall.product.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品响应 VO，与数据库实体隔离，便于接口契约独立演进。
 */
public record ProductVO(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stock,
        Long categoryId,
        Integer status,
        LocalDateTime createTime,
        LocalDateTime updateTime) {
}
