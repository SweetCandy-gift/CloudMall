package com.cloudmall.order.service;

import com.cloudmall.order.dto.OrderCreateDTO;
import com.cloudmall.order.vo.OrderVO;

/**
 * 订单业务服务，负责创建和查询订单。
 */
public interface OrderService {

    OrderVO create(OrderCreateDTO createDTO);

    OrderVO getById(Long id);
}
