package com.cloudmall.gateway.filter;

import com.cloudmall.common.security.JwtTokenCodec;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtAuthenticationFilterTests {

    private static final String SECRET =
            "Y2xvdWRtYWxsLWRlbW8tand0LXNlY3JldC1rZXktMjAyNg==";

    private JwtTokenCodec jwtTokenCodec;
    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        jwtTokenCodec = new JwtTokenCodec(SECRET, "cloud-mall", Duration.ofHours(2));
        filter = new JwtAuthenticationFilter(jwtTokenCodec);
    }

    @Test
    void shouldReturnUnauthorizedWhenTokenIsMissing() {
        MockServerWebExchange exchange = exchange("/api/product/products/7", null, null);
        AtomicBoolean chainCalled = new AtomicBoolean(false);

        filter.filter(exchange, ignored -> {
            chainCalled.set(true);
            return Mono.empty();
        }).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
        assertFalse(chainCalled.get());
    }

    @Test
    void shouldReturnUnauthorizedWhenTokenIsInvalid() {
        MockServerWebExchange exchange = exchange(
                "/api/order/orders/10", "Bearer invalid-token", null);

        filter.filter(exchange, ignored -> Mono.empty()).block();

        assertEquals(HttpStatus.UNAUTHORIZED, exchange.getResponse().getStatusCode());
    }

    @Test
    void shouldAddTrustedUserIdWhenTokenIsValid() {
        String token = jwtTokenCodec.generate(7L);
        MockServerWebExchange exchange = exchange(
                "/api/order/orders/10", "Bearer " + token, "999");
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();

        filter.filter(exchange, forwarded -> {
            forwardedExchange.set(forwarded);
            return Mono.empty();
        }).block();

        assertEquals("7", forwardedExchange.get().getRequest()
                .getHeaders().getFirst(JwtAuthenticationFilter.USER_ID_HEADER));
        assertNull(exchange.getResponse().getStatusCode());
    }

    @Test
    void shouldAllowLoginAndRemoveUntrustedUserId() {
        MockServerWebExchange exchange = exchange(
                "/api/user/users/login", null, "999");
        AtomicReference<ServerWebExchange> forwardedExchange = new AtomicReference<>();

        filter.filter(exchange, forwarded -> {
            forwardedExchange.set(forwarded);
            return Mono.empty();
        }).block();

        assertTrue(forwardedExchange.get().getRequest()
                .getHeaders().getOrEmpty(JwtAuthenticationFilter.USER_ID_HEADER).isEmpty());
        assertNull(exchange.getResponse().getStatusCode());
    }

    private MockServerWebExchange exchange(String path, String authorization, String userId) {
        MockServerHttpRequest.BaseBuilder<?> requestBuilder = MockServerHttpRequest.get(path);
        if (authorization != null) {
            requestBuilder.header(HttpHeaders.AUTHORIZATION, authorization);
        }
        if (userId != null) {
            requestBuilder.header(JwtAuthenticationFilter.USER_ID_HEADER, userId);
        }
        return MockServerWebExchange.from(requestBuilder.build());
    }
}
