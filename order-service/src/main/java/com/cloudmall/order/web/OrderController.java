package com.cloudmall.order.web;

import com.cloudmall.order.dto.OrderCreateDTO;
import com.cloudmall.order.service.OrderService;
import com.cloudmall.order.vo.OrderVO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * 订单创建与查询接口，业务编排由 OrderService 完成。
 */
@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderVO createOrder(@Valid @RequestBody OrderCreateDTO createDTO) {
        return orderService.create(createDTO);
    }

    @GetMapping("/{id}")
    public OrderVO getOrder(@PathVariable("id") Long id) {
        return orderService.getById(id);
    }
}
