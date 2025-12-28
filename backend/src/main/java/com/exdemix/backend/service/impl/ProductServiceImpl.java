package com.exdemix.backend.service.impl;

import com.exdemix.backend.converter.ProductConverter;
import com.exdemix.backend.dao.ProductDAO;
import com.exdemix.backend.dao.impl.ProductDAOImpl;
import com.exdemix.backend.entity.Product;
import com.exdemix.backend.entity.vo.ProductListResponseVO;
import com.exdemix.backend.service.ProductService;

import java.util.ArrayList;
import java.util.List;

/**
 * 商品服务实现类
 */
public class ProductServiceImpl implements ProductService {
    /**
     * 商品数据访问对象
     */
    private final ProductDAO productDAO;

    /**
     * 商品服务实现类构造函数
     */
    public ProductServiceImpl() {
        this.productDAO = new ProductDAOImpl();
    }

    /**
     * 获取所有商品
     * @return 商品列表
     */
    @Override
    public ProductListResponseVO getAllProducts() {
        List<Product> productList = productDAO.getAllProducts();
        return ProductConverter.ListToProductListVO(productList, "Products retrieved successfully");
    }
}
