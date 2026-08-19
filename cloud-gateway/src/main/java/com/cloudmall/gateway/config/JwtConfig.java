package com.cloudmall.gateway.config;

import com.cloudmall.common.security.JwtTokenCodec;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Gateway JWT 验证组件配置。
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
