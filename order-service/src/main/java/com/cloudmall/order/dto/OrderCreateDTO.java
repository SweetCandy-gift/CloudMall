package com.cloudmall.order.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 创建订单请求 DTO。
 *
 * @param userId    用户标识
 * @param productId 商品标识
 * @param quantity  购买数量
 */
public record OrderCreateDTO(
        @NotNull(message = "用户标识不能为空")
        @Min(value = 1, message = "用户标识必须大于 0")
        Long userId,

        @NotNull(message = "商品标识不能为空")
        @Min(value = 1, message = "商品标识必须大于 0")
        Long productId,

        @NotNull(message = "购买数量不能为空")
        @Min(value = 1, message = "购买数量必须大于 0")
        Integer quantity) {
}
