package com.cloudmall.product.cache;

import com.cloudmall.product.config.ProductCacheProperties;
import com.cloudmall.product.vo.ProductVO;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Optional;

/**
 * 商品详情 Redis 缓存。
 *
 * <p>商品详情读取频率通常远高于修改频率，缓存热点详情可以降低 MySQL 查询压力并缩短响应时间。</p>
 *
 * <p>Redis 负责保存带过期时间的查询副本，适合快速读取；MySQL 负责持久化和事务，始终是商品数据的
 * 最终事实来源。缓存不可用或数据损坏时回退到 MySQL，不让缓存取代数据库。</p>
 */
@Component
public class ProductDetailCache {

    static final String KEY_PREFIX = "product:detail:";

    private static final Logger LOGGER = LoggerFactory.getLogger(ProductDetailCache.class);

    private final StringRedisTemplate redisTemplate;
    private final ObjectMapper objectMapper;
    private final ProductCacheProperties cacheProperties;

    public ProductDetailCache(
            StringRedisTemplate redisTemplate,
            ObjectMapper objectMapper,
            ProductCacheProperties cacheProperties) {
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.cacheProperties = cacheProperties;
    }

    public Optional<ProductVO> get(Long productId) {
        String key = buildKey(productId);
        try {
            String json = redisTemplate.opsForValue().get(key);
            if (!StringUtils.hasText(json)) {
                return Optional.empty();
            }
            return Optional.of(objectMapper.readValue(json, ProductVO.class));
        } catch (JsonProcessingException exception) {
            LOGGER.warn("商品缓存反序列化失败，将回退到 MySQL，key={}，error={}", key, exception.getMessage());
            deleteQuietly(key);
            return Optional.empty();
        } catch (DataAccessException exception) {
            LOGGER.warn("读取商品缓存失败，将回退到 MySQL，key={}，error={}", key, exception.getMessage());
            return Optional.empty();
        }
    }

    public void put(ProductVO product) {
        String key = buildKey(product.id());
        try {
            String json = objectMapper.writeValueAsString(product);
            redisTemplate.opsForValue().set(key, json, cacheProperties.getDetailTtl());
        } catch (JsonProcessingException | DataAccessException exception) {
            // 缓存回填失败不影响已经从 MySQL 查询成功的商品响应。
            LOGGER.warn("写入商品缓存失败，key={}，error={}", key, exception.getMessage());
        }
    }

    private String buildKey(Long productId) {
        return KEY_PREFIX + productId;
    }

    private void deleteQuietly(String key) {
        try {
            redisTemplate.delete(key);
        } catch (DataAccessException exception) {
            LOGGER.warn("清理损坏的商品缓存失败，key={}，error={}", key, exception.getMessage());
        }
    }
}
