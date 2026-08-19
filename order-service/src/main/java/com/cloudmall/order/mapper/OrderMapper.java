package com.cloudmall.order.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudmall.order.entity.Order;
import org.apache.ibatis.annotations.Mapper;

/**
 * 订单表 Mapper，复用 MyBatis-Plus 基础 CRUD 能力。
 */
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
}
