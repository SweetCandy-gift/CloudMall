package com.cloudmall.user.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 密码编码配置。
 *
 * <p>密码不能明文保存：一旦数据库泄露，明文会直接暴露用户凭据，并可能危及用户在其他系统的账户。
 * BCrypt 是带随机盐的自适应单向哈希，只保存不可逆摘要，校验时也不需要还原原密码。</p>
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
