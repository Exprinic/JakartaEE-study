// src/main/java/com/exdemix/backend/dao/CartItemDAO.java
package com.exdemix.backend.dao;

import com.exdemix.backend.entity.CartItem;

import java.util.List;

/**
 * 购物车项数据访问接口
 */
public interface CartItemDAO {
    List<CartItem> findByUserId(Long userId);
    CartItem findByUserIdAndProductId(Long userId, Long productId);
    void save(CartItem cartItem, Long userId);
    void updateQuantity(Long userId, Long productId, Integer quantity);
    void deleteByUserIdAndProductId(Long userId, Long productId);
    void deleteByUserId(Long userId);
    void clearCart(Long userId);
}
