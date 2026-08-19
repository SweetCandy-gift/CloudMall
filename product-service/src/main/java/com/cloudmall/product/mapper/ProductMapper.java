package com.cloudmall.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.cloudmall.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品表 Mapper，复用 MyBatis-Plus 基础 CRUD 能力。
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
