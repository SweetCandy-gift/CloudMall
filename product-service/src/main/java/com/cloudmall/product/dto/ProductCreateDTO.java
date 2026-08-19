package com.cloudmall.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

/**
 * 新增商品请求 DTO，只接收客户端允许创建的商品字段。
 *
 * @param name        商品名称
 * @param description 商品描述
 * @param price       商品价格
 * @param stock       展示库存，本阶段不实现扣减业务
 * @param categoryId  分类标识
 * @param status      状态，1 表示上架，0 表示下架
 */
public record ProductCreateDTO(
        @NotBlank(message = "商品名称不能为空")
        @Size(max = 100, message = "商品名称不能超过 100 个字符")
        String name,

        @Size(max = 1000, message = "商品描述不能超过 1000 个字符")
        String description,

        @NotNull(message = "商品价格不能为空")
        @DecimalMin(value = "0.00", message = "商品价格不能小于 0")
        @Digits(integer = 8, fraction = 2, message = "商品价格最多 8 位整数和 2 位小数")
        BigDecimal price,

        @NotNull(message = "商品库存不能为空")
        @Min(value = 0, message = "商品库存不能小于 0")
        Integer stock,

        @NotNull(message = "商品分类不能为空")
        @Min(value = 1, message = "商品分类标识必须大于 0")
        Long categoryId,

        @Min(value = 0, message = "商品状态不能小于 0")
        @Max(value = 1, message = "商品状态只能为 0 或 1")
        Integer status) {
}
