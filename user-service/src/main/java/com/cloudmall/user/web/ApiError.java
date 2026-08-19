package com.cloudmall.user.web;

/**
 * 用户接口统一错误响应。
 *
 * @param code    HTTP 状态码
 * @param message 可读错误信息
 */
public record ApiError(int code, String message) {
}
