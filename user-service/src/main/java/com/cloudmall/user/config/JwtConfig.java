package com.cloudmall.user.config;

import com.cloudmall.common.security.JwtTokenCodec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 用户服务 JWT 签发组件配置。
 */
@Configuration
@EnableConfigurationProperties(JwtProperties.class)
public class JwtConfig {

    @Bean
    public JwtTokenCodec jwtTokenCodec(JwtProperties properties) {
        return new JwtTokenCodec(
                properties.getSecret(), properties.getIssuer(), properties.getExpiration());
    }
}
