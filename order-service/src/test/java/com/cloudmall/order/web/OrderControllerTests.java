package com.cloudmall.order.web;

import com.cloudmall.order.dto.OrderCreateDTO;
import com.cloudmall.order.exception.OrderBusinessException;
import com.cloudmall.order.service.OrderService;
import com.cloudmall.order.vo.OrderVO;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(OrderController.class)
class OrderControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private OrderService orderService;

    @Test
    void shouldCreateOrder() throws Exception {
        when(orderService.create(any(OrderCreateDTO.class))).thenReturn(order(10L));

        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":3,"productId":7,"quantity":2}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.productName").value("机械键盘"))
                .andExpect(jsonPath("$.totalAmount").value(398.00));
    }

    @Test
    void shouldReturnOrderDetail() throws Exception {
        when(orderService.getById(10L)).thenReturn(order(10L));

        mockMvc.perform(get("/orders/{id}", 10L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.orderNo").value("ORD202608200001"))
                .andExpect(jsonPath("$.userId").value(3));
    }

    @Test
    void shouldReturnNotFoundForMissingOrder() throws Exception {
        when(orderService.getById(99L))
                .thenThrow(new OrderBusinessException(HttpStatus.NOT_FOUND, "订单不存在"));

        mockMvc.perform(get("/orders/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("订单不存在"));
    }

    @Test
    void shouldRejectInvalidOrder() throws Exception {
        mockMvc.perform(post("/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"userId":0,"productId":0,"quantity":0}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400));
    }

    private OrderVO order(Long id) {
        LocalDateTime now = LocalDateTime.of(2026, 8, 20, 12, 0);
        return new OrderVO(id, "ORD202608200001", 3L, 7L, "机械键盘",
                new BigDecimal("199.00"), 2, new BigDecimal("398.00"), 0, now, now);
    }
}
