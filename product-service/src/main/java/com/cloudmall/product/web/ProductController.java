package com.cloudmall.product.web;

import com.cloudmall.product.dto.ProductCreateDTO;
import com.cloudmall.product.service.ProductService;
import com.cloudmall.product.vo.ProductVO;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 商品查询与新增接口，只处理 HTTP 协议，商品规则由 ProductService 维护。
 */
@RestController
@RequestMapping("/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{id}")
    public ProductVO getProduct(@PathVariable("id") Long id) {
        return productService.getById(id);
    }

    @GetMapping("/list")
    public List<ProductVO> listProducts() {
        return productService.listProducts();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductVO createProduct(@Valid @RequestBody ProductCreateDTO createDTO) {
        return productService.create(createDTO);
    }
}
