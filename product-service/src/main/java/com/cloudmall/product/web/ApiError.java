package com.cloudmall.product.web;

/**
 * 商品接口统一错误响应。
 */
public record ApiError(int code, String message) {
}
