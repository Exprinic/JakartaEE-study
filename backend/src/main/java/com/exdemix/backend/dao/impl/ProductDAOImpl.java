// src/main/java/com/exdemix/backend/dao/impl/ProductDAOImpl.java
package com.exdemix.backend.dao.impl;

import com.exdemix.backend.dao.ProductDAO;
import com.exdemix.backend.entity.Product;
import com.exdemix.backend.util.ConnectionPool;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品数据访问对象实现类
 */
@Slf4j
public class ProductDAOImpl implements ProductDAO {
    /**
     * 查询获取所有商品
     * @return 商品列表
     */
    @Override
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products";
        
        try (Connection conn = ConnectionPool.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Product product = Product.builder()
                    .id(rs.getLong("id"))
                    .name(rs.getString("name"))
                    .price(rs.getDouble("price"))
                    .description(rs.getString("description"))
                    .category(rs.getString("category"))
                    .imageUrl(rs.getString("image_url"))
                    .build();
                
                products.add(product);
            }
        } catch (SQLException e) {
            log.error("Error fetching all products: {}", e.getMessage());
        }
        return products;
    }

    /**
     * 查询商品
     * @param productId 商品ID
     * @return 商品
     */
    @Override
    public Product getProductByProductId(Long productId) {
        Product product = null;
        String sql = "SELECT * FROM products WHERE id = ?";

        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, productId);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                product = Product.builder()
                    .id(rs.getLong("id"))
                    .name(rs.getString("name"))
                    .price(rs.getDouble("price"))
                    .description(rs.getString("description"))
                    .category(rs.getString("category"))
                    .imageUrl(rs.getString("image_url"))
                    .build();
            }
        } catch (SQLException e) {
            log.error("Error fetching product by id {}: {}", productId, e.getMessage());
        }
        return product;
    }
}
