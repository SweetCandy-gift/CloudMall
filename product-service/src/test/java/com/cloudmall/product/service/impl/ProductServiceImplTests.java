package com.cloudmall.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.cloudmall.product.cache.ProductDetailCache;
import com.cloudmall.product.dto.ProductCreateDTO;
import com.cloudmall.product.entity.Product;
import com.cloudmall.product.exception.ProductBusinessException;
import com.cloudmall.product.mapper.ProductMapper;
import com.cloudmall.product.vo.ProductVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProductServiceImplTests {

    @Mock
    private ProductMapper productMapper;
    @Mock
    private ProductDetailCache productDetailCache;

    private ProductServiceImpl productService;

    @BeforeEach
    void setUp() {
        productService = new ProductServiceImpl(productMapper, productDetailCache);
    }

    @Test
    void shouldQueryDatabaseAndCacheProductWhenCacheMisses() {
        Product product = product(7L, "机械键盘");
        when(productDetailCache.get(7L)).thenReturn(Optional.empty());
        when(productMapper.selectById(7L)).thenReturn(product);

        ProductVO result = productService.getById(7L);

        assertEquals(7L, result.id());
        assertEquals("机械键盘", result.name());
        assertEquals(new BigDecimal("199.00"), result.price());
        verify(productDetailCache).put(result);
    }

    @Test
    void shouldReturnCachedProductWithoutQueryingDatabase() {
        ProductVO cachedProduct = productVO(7L, "缓存键盘");
        when(productDetailCache.get(7L)).thenReturn(Optional.of(cachedProduct));

        ProductVO result = productService.getById(7L);

        assertEquals("缓存键盘", result.name());
        verify(productMapper, never()).selectById(7L);
    }

    @Test
    void shouldReportMissingProduct() {
        when(productDetailCache.get(99L)).thenReturn(Optional.empty());
        when(productMapper.selectById(99L)).thenReturn(null);

        ProductBusinessException exception = assertThrows(
                ProductBusinessException.class, () -> productService.getById(99L));

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatus());
        assertEquals("商品不存在", exception.getMessage());
    }

    @Test
    void shouldReturnProductList() {
        when(productMapper.selectList(org.mockito.ArgumentMatchers.<Wrapper<Product>>any()))
                .thenReturn(List.of(product(2L, "鼠标"), product(1L, "键盘")));

        List<ProductVO> result = productService.listProducts();

        assertEquals(2, result.size());
        assertEquals("鼠标", result.get(0).name());
        assertEquals("键盘", result.get(1).name());
    }

    @Test
    void shouldCreateProductWithDefaultStatus() {
        when(productMapper.insert(any(Product.class))).thenAnswer(invocation -> {
            Product product = invocation.getArgument(0);
            product.setId(10L);
            return 1;
        });

        ProductVO result = productService.create(new ProductCreateDTO(
                " 机械键盘 ", "有线键盘", new BigDecimal("199.00"), 20, 3L, null));

        assertEquals(10L, result.id());
        assertEquals("机械键盘", result.name());
        assertEquals(1, result.status());
        assertNotNull(result.createTime());
        verify(productMapper).insert(org.mockito.ArgumentMatchers.<Product>argThat(product ->
                product.getStock() == 20 && product.getUpdateTime() != null));
    }

    private Product product(Long id, String name) {
        LocalDateTime now = LocalDateTime.of(2026, 8, 20, 12, 0);
        Product product = new Product();
        product.setId(id);
        product.setName(name);
        product.setDescription("商品描述");
        product.setPrice(new BigDecimal("199.00"));
        product.setStock(20);
        product.setCategoryId(3L);
        product.setStatus(1);
        product.setCreateTime(now);
        product.setUpdateTime(now);
        return product;
    }

    private ProductVO productVO(Long id, String name) {
        Product product = product(id, name);
        return new ProductVO(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getStock(), product.getCategoryId(), product.getStatus(),
                product.getCreateTime(), product.getUpdateTime());
    }
}
