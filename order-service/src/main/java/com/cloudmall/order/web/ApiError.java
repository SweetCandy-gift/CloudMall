package com.cloudmall.order.web;

/**
 * 订单接口统一错误响应。
 */
public record ApiError(int code, String message) {
}
