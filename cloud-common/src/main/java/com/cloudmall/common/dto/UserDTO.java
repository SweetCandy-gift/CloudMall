package com.cloudmall.common.dto;

/**
 * 用户服务对外传输的公共数据契约。
 *
 * <p>DTO 放在公共模块中，是为了让服务提供方与调用方共享稳定的数据结构；
 * DTO 不包含用户服务内部实体或数据库映射，避免跨服务泄露实现细节。</p>
 *
 * @param id          用户标识
 * @param username    用户名
 * @param displayName 用户展示名称
 */
public record UserDTO(Long id, String username, String displayName) {
}
