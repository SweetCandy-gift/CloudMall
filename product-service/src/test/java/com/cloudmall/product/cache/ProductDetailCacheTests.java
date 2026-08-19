package com.cloudmall.product.cache;

import com.cloudmall.product.config.ProductCacheProperties;
import com.cloudmall.product.vo.ProductVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductDetailCacheTests {

    @Mock
    private StringRedisTemplate redisTemplate;
    @Mock
    private ValueOperations<String, String> valueOperations;

    private ObjectMapper objectMapper;
    private ProductDetailCache productDetailCache;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper().findAndRegisterModules();
        ProductCacheProperties properties = new ProductCacheProperties();
        properties.setDetailTtl(Duration.ofMinutes(10));
        productDetailCache = new ProductDetailCache(redisTemplate, objectMapper, properties);
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    void shouldReadProductUsingRequiredKey() throws Exception {
        ProductVO product = product();
        when(valueOperations.get("product:detail:7"))
                .thenReturn(objectMapper.writeValueAsString(product));

        Optional<ProductVO> result = productDetailCache.get(7L);

        assertTrue(result.isPresent());
        assertEquals("机械键盘", result.orElseThrow().name());
        verify(valueOperations).get("product:detail:7");
    }

    @Test
    void shouldWriteProductWithConfiguredTtl() {
        ProductVO product = product();

        productDetailCache.put(product);

        verify(valueOperations).set(
                org.mockito.ArgumentMatchers.eq("product:detail:7"),
                anyString(),
                org.mockito.ArgumentMatchers.eq(Duration.ofMinutes(10)));
    }

    @Test
    void shouldDeleteBrokenCacheAndReturnMiss() {
        when(valueOperations.get("product:detail:7")).thenReturn("not-json");

        Optional<ProductVO> result = productDetailCache.get(7L);

        assertTrue(result.isEmpty());
        verify(redisTemplate).delete("product:detail:7");
    }

    private ProductVO product() {
        LocalDateTime now = LocalDateTime.of(2026, 8, 20, 12, 0);
        return new ProductVO(7L, "机械键盘", "商品描述", new BigDecimal("199.00"),
                20, 3L, 1, now, now);
    }
}
