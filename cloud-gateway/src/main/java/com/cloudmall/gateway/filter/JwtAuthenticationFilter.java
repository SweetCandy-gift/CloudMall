package com.cloudmall.gateway.filter;

import com.cloudmall.common.security.JwtTokenCodec;
import io.jsonwebtoken.JwtException;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.Set;

/**
 * Gateway 统一 JWT 鉴权过滤器。
 *
 * <p>微服务需要统一认证，否则每个服务都要重复解析令牌并可能形成不同安全规则。
 * Gateway 是外部请求的统一入口，在路由前完成验签并传递可信 userId，可以让下游专注业务。</p>
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    public static final String USER_ID_HEADER = "X-User-Id";

    private static final String BEARER_PREFIX = "Bearer ";
    private static final Set<String> PUBLIC_PATHS = Set.of(
            "/api/user/users/login",
            "/api/user/users/register");

    private final JwtTokenCodec jwtTokenCodec;

    public JwtAuthenticationFilter(JwtTokenCodec jwtTokenCodec) {
        this.jwtTokenCodec = jwtTokenCodec;
    }

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerWebExchange cleanExchange = removeUntrustedUserId(exchange);
        String path = cleanExchange.getRequest().getURI().getPath();
        if (PUBLIC_PATHS.contains(path)) {
            return chain.filter(cleanExchange);
        }

        String authorization = cleanExchange.getRequest().getHeaders().getFirst(HttpHeaders.AUTHORIZATION);
        if (authorization == null
                || !authorization.regionMatches(true, 0, BEARER_PREFIX, 0, BEARER_PREFIX.length())
                || authorization.length() == BEARER_PREFIX.length()) {
            return unauthorized(cleanExchange);
        }

        try {
            Long userId = jwtTokenCodec.parseUserId(authorization.substring(BEARER_PREFIX.length()).trim());
            ServerHttpRequest authenticatedRequest = cleanExchange.getRequest().mutate()
                    .header(USER_ID_HEADER, userId.toString())
                    .build();
            return chain.filter(cleanExchange.mutate().request(authenticatedRequest).build());
        } catch (JwtException | IllegalArgumentException exception) {
            return unauthorized(cleanExchange);
        }
    }

    private ServerWebExchange removeUntrustedUserId(ServerWebExchange exchange) {
        ServerHttpRequest request = exchange.getRequest().mutate()
                .headers(headers -> headers.remove(USER_ID_HEADER))
                .build();
        return exchange.mutate().request(request).build();
    }

    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED);
        return exchange.getResponse().setComplete();
    }

    @Override
    public int getOrder() {
        return -100;
    }
}
