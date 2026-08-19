package com.cloudmall.user.vo;

/**
 * 登录成功响应，仅返回访问令牌。
 */
public record LoginVO(String token) {
}
