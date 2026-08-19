package com.cloudmall.user.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * 用户注册请求 DTO，只接收客户端允许提交的数据。
 *
 * @param username 用户名
 * @param password 原始密码，仅在请求处理期间存在
 * @param nickname 昵称
 * @param phone    手机号
 */
public record UserRegisterDTO(
        @NotBlank(message = "用户名不能为空")
        @Size(min = 3, max = 32, message = "用户名长度必须为 3 到 32 个字符")
        String username,

        @NotBlank(message = "密码不能为空")
        @Size(min = 8, max = 72, message = "密码长度必须为 8 到 72 个字符")
        String password,

        @Size(max = 64, message = "昵称长度不能超过 64 个字符")
        String nickname,

        @Pattern(regexp = "^$|^1\\d{10}$", message = "手机号格式不正确")
        String phone) {
}
