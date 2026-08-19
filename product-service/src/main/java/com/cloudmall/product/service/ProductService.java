package com.cloudmall.product.service;

import com.cloudmall.product.dto.ProductCreateDTO;
import com.cloudmall.product.vo.ProductVO;

import java.util.List;

/**
 * 商品业务服务，集中维护商品创建和查询规则。
 */
public interface ProductService {

    ProductVO getById(Long id);

    List<ProductVO> listProducts();

    ProductVO create(ProductCreateDTO createDTO);
}
