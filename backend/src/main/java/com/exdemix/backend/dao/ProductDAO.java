package com.exdemix.backend.dao;

import com.exdemix.backend.entity.Product;

import java.util.List;

/**
 * 商品数据访问接口
 */
public interface ProductDAO {
    List<Product> getAllProducts();
    Product getProductByProductId(Long productId);
}
