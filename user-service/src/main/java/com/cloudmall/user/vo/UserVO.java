package com.cloudmall.user.vo;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 用户基本信息响应 VO，明确排除密码字段。
 *
 * @param id          用户标识
 * @param username    用户名
 * @param nickname    昵称
 * @param phone       手机号
 * @param status      状态，1 表示正常
 */
public record UserVO(
        Long id,
        String username,
        String nickname,
        String phone,
        Integer status) {

    /**
     * 兼容 v0.4 的跨服务 UserDTO 契约，Feign 调用方仍可读取 displayName。
     */
    @JsonProperty("displayName")
    public String displayName() {
        return nickname;
    }
}
