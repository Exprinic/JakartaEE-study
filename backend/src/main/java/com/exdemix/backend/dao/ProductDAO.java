package com.exdemix.backend.dao;

import com.exdemix.backend.entity.Product;

import java.util.List;

public interface ProductDAO {
    List<Product> getAllProducts();
    List<Product> getProductsByCategory(String category);
}
