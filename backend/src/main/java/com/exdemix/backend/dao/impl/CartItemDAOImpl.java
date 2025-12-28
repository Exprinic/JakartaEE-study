// src/main/java/com/exdemix/backend/dao/impl/CartItemDAOImpl.java
package com.exdemix.backend.dao.impl;

import com.exdemix.backend.dao.CartItemDAO;
import com.exdemix.backend.entity.CartItem;
import com.exdemix.backend.entity.Product;
import com.exdemix.backend.util.ConnectionPool;
import lombok.extern.slf4j.Slf4j;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
/**
 * 购物车项数据访问对象实现类
 */
@Slf4j
public class CartItemDAOImpl implements CartItemDAO {
    
    /**
     * 根据用户ID查找购物车项
     * @param userId 用户ID
     * @return 购物车项列表
     */
    @Override
    public List<CartItem> findByUserId(Long userId) {
        List<CartItem> cartItems = new ArrayList<>();
        String sql = "SELECT cart_items.product_id,cart_items.quantity,products.name,products.price,products.image_url FROM cart_items,products WHERE user_id = ? AND cart_items.product_id = products.id";
        
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                CartItem item = CartItem.builder()
                    .name(rs.getString("name"))
                    .productId(rs.getLong("product_id"))
                    .quantity(rs.getInt("quantity"))
                    .price(rs.getDouble("price"))
                    .imageUrl(rs.getString("image_url"))
                    .build();
                
                cartItems.add(item);
            }
        } catch (SQLException e) {
            log.error("Error finding cart items by user ID: {}", userId, e);
        }
        return cartItems;
    }
    /**
     * 根据用户ID和产品ID查找购物车项
     * @param userId 用户ID
     * @param productId 产品ID
     * @return 购物车项
     */
    @Override
    public CartItem findByUserIdAndProductId(Long userId, Long productId) {
        String sql = "SELECT cart_items.product_id,cart_items.quantity,products.name,products.price,products.image_url FROM cart_items,products WHERE user_id = ? AND product_id = ? AND cart_items.product_id = products.id";
        
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, productId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return CartItem.builder()
                    .name(rs.getString("name"))
                    .productId(rs.getLong("product_id"))
                    .quantity(rs.getInt("quantity"))
                    .price(rs.getDouble("price"))
                    .imageUrl(rs.getString("image_url"))
                    .build();
            }
        } catch (SQLException e) {
            log.error("Error finding cart item by user ID: {} and product ID: {}", userId, productId, e);
        }
        return null;
    }
    
    /**
     * 保存购物车项
     * @param cartItem 购物车项
     * @param userId 用户ID
     */
    @Override
    public void save(CartItem cartItem, Long userId) {
        String sql = "INSERT INTO cart_items (user_id, product_id, quantity) VALUES (?, ?, ?)";
        
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, cartItem.getProductId());
            stmt.setInt(3, cartItem.getQuantity());

            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Error saving cart item: {}", cartItem, e);
        }
    }
    /**
     * 更新购物车项数量
     * @param userId 用户ID
     * @param productId 产品ID
     * @param quantity 数量
     */
    @Override
    public void updateQuantity(Long userId, Long productId, Integer quantity) {
        String sql = "UPDATE cart_items SET quantity = ?, updated_at = CURRENT_TIMESTAMP WHERE user_id = ? AND product_id = ?";
        
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, quantity);
            stmt.setLong(2, userId);
            stmt.setLong(3, productId);
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Error updating cart item quantity for user ID: {} and product ID: {}", userId, productId, e);
        }
    }

    /**
     * 删除购物车项
     * @param userId 用户ID
     * @param productId 产品ID
     */
    @Override
    public void deleteByUserIdAndProductId(Long userId, Long productId) {
        String sql = "DELETE FROM cart_items WHERE user_id = ? AND product_id = ?";
        
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            stmt.setLong(2, productId);
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Error deleting cart item for user ID: {} and product ID: {}", userId, productId, e);
        }
    }

    /**
     * 删除用户购物车项
     * @param userId 用户ID
     */
    @Override
    public void deleteByUserId(Long userId) {
        String sql = "DELETE FROM cart_items WHERE user_id = ?";
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setLong(1, userId);

            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Error deleting cart items for user ID: {}", userId, e);
        }
    }

    /**
     * 清空购物车
     * @param userId 用户ID
     */
    @Override
    public void clearCart(Long userId) {
        String sql = "DELETE FROM cart_items WHERE user_id = ?";
        
        try (Connection conn = ConnectionPool.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setLong(1, userId);
            
            stmt.executeUpdate();
        } catch (SQLException e) {
            log.error("Error clearing cart for user ID: {}", userId, e);
        }
    }
}
