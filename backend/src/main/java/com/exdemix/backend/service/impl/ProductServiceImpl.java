package com.exdemix.backend.service.impl;

import com.exdemix.backend.converter.ProductConverter;
import com.exdemix.backend.dao.ProductDAO;
import com.exdemix.backend.dao.impl.ProductDAOImpl;
import com.exdemix.backend.entity.Product;
import com.exdemix.backend.entity.vo.ProductListResponseVO;
import com.exdemix.backend.service.ProductService;

import java.util.ArrayList;
import java.util.List;

public class ProductServiceImpl implements ProductService {
    private final ProductDAO productDAO;
    public ProductServiceImpl() {
        this.productDAO = new ProductDAOImpl();
    }

    @Override
    public ProductListResponseVO getAllProducts() {
        List<Product> productList = productDAO.getAllProducts();
        return ProductConverter.ListToProductListVO(productList, "Products retrieved successfully");
    }
}
