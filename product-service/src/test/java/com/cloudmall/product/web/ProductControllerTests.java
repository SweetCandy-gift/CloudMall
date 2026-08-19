package com.cloudmall.product.web;

import com.cloudmall.product.dto.ProductCreateDTO;
import com.cloudmall.product.exception.ProductBusinessException;
import com.cloudmall.product.service.ProductService;
import com.cloudmall.product.vo.ProductVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
class ProductControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private ProductService productService;

    @Test
    void shouldReturnProductDetail() throws Exception {
        when(productService.getById(7L)).thenReturn(product(7L, "机械键盘"));

        mockMvc.perform(get("/products/{id}", 7L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.name").value("机械键盘"))
                .andExpect(jsonPath("$.stock").value(20));
    }

    @Test
    void shouldReturnNotFoundForMissingProduct() throws Exception {
        when(productService.getById(99L))
                .thenThrow(new ProductBusinessException(HttpStatus.NOT_FOUND, "商品不存在"));

        mockMvc.perform(get("/products/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("商品不存在"));
    }

    @Test
    void shouldReturnProductList() throws Exception {
        when(productService.listProducts())
                .thenReturn(List.of(product(2L, "鼠标"), product(1L, "键盘")));

        mockMvc.perform(get("/products/list"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].name").value("鼠标"));
    }

    @Test
    void shouldCreateProduct() throws Exception {
        when(productService.create(any(ProductCreateDTO.class)))
                .thenReturn(product(10L, "机械键盘"));

        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "机械键盘",
                                  "description": "有线键盘",
                                  "price": 199.00,
                                  "stock": 20,
                                  "categoryId": 3,
                                  "status": 1
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.name").value("机械键盘"));
    }

    @Test
    void shouldRejectInvalidProduct() throws Exception {
        mockMvc.perform(post("/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"","price":-1,"stock":-1,"categoryId":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    private ProductVO product(Long id, String name) {
        LocalDateTime now = LocalDateTime.of(2026, 8, 20, 12, 0);
        return new ProductVO(id, name, "商品描述", new BigDecimal("199.00"),
                20, 3L, 1, now, now);
    }
}
