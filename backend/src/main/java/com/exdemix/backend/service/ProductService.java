package com.exdemix.backend.service;

import com.exdemix.backend.entity.vo.ProductListResponseVO;

/**
 * 商品服务接口
 */
public interface ProductService {
    ProductListResponseVO getAllProducts();
}
