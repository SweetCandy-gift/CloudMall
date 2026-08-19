package com.cloudmall.product.service.impl;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.cloudmall.product.cache.ProductDetailCache;
import com.cloudmall.product.dto.ProductCreateDTO;
import com.cloudmall.product.entity.Product;
import com.cloudmall.product.exception.ProductBusinessException;
import com.cloudmall.product.mapper.ProductMapper;
import com.cloudmall.product.service.ProductService;
import com.cloudmall.product.vo.ProductVO;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 商品业务服务实现。
 *
 * <p>商品服务独立拆分，是因为商品资料、价格、上下架和库存的变化频率与用户账户不同，
 * 独立服务可以按商品访问压力单独发布和扩容，并保护清晰的领域边界。</p>
 *
 * <p>商品数据库不能和用户数据库混合：共享数据库会让服务绕过 API 直接依赖彼此表结构，
 * 导致一次表结构变更影响多个服务。商品库只由商品服务维护，用户等服务通过契约协作。</p>
 */
@Service
public class ProductServiceImpl implements ProductService {

    private static final int DEFAULT_STATUS = 1;

    private final ProductMapper productMapper;
    private final ProductDetailCache productDetailCache;

    public ProductServiceImpl(ProductMapper productMapper, ProductDetailCache productDetailCache) {
        this.productMapper = productMapper;
        this.productDetailCache = productDetailCache;
    }

    @Override
    public ProductVO getById(Long id) {
        // Cache-Aside：先查 Redis，未命中再查 MySQL 并回填带 TTL 的缓存。
        ProductVO cachedProduct = productDetailCache.get(id).orElse(null);
        if (cachedProduct != null) {
            return cachedProduct;
        }
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new ProductBusinessException(HttpStatus.NOT_FOUND, "商品不存在");
        }
        ProductVO productVO = toProductVO(product);
        productDetailCache.put(productVO);
        return productVO;
    }

    @Override
    public List<ProductVO> listProducts() {
        return productMapper.selectList(Wrappers.<Product>lambdaQuery()
                        .orderByDesc(Product::getId))
                .stream()
                .map(this::toProductVO)
                .toList();
    }

    @Override
    @Transactional
    public ProductVO create(ProductCreateDTO createDTO) {
        LocalDateTime now = LocalDateTime.now();
        Product product = new Product();
        product.setName(createDTO.name().trim());
        product.setDescription(createDTO.description());
        product.setPrice(createDTO.price());
        product.setStock(createDTO.stock());
        product.setCategoryId(createDTO.categoryId());
        product.setStatus(createDTO.status() == null ? DEFAULT_STATUS : createDTO.status());
        product.setCreateTime(now);
        product.setUpdateTime(now);
        productMapper.insert(product);
        return toProductVO(product);
    }

    private ProductVO toProductVO(Product product) {
        return new ProductVO(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getStock(),
                product.getCategoryId(),
                product.getStatus(),
                product.getCreateTime(),
                product.getUpdateTime());
    }
}
