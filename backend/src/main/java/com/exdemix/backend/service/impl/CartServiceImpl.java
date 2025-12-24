// src/main/java/com/exdemix/backend/service/impl/CartServiceImpl.java
package com.exdemix.backend.service.impl;

import com.exdemix.backend.dao.CartItemDAO;
import com.exdemix.backend.dao.ProductDAO;
import com.exdemix.backend.dao.impl.CartItemDAOImpl;
import com.exdemix.backend.dao.impl.ProductDAOImpl;
import com.exdemix.backend.entity.Cart;
import com.exdemix.backend.entity.CartItem;
import com.exdemix.backend.entity.Product;
import com.exdemix.backend.entity.dto.AddToCartDTO;
import com.exdemix.backend.service.CartService;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class CartServiceImpl implements CartService {
    private CartItemDAO cartItemDAO = new CartItemDAOImpl();
    private ProductDAO productDAO = new ProductDAOImpl();
    
    @Override
    public Cart addToCart(AddToCartDTO dto) {
        // 检查商品是否已存在于购物车
        CartItem existingItem = cartItemDAO.findByUserIdAndProductId(dto.getUserId(), dto.getProductId());
        
        if (existingItem != null) {
            // 商品已存在，更新数量
            cartItemDAO.updateQuantity(dto.getUserId(), dto.getProductId(), existingItem.getQuantity() + 1);
        } else {
            // 添加新商品
            CartItem newItem = CartItem.builder()
                .userId(dto.getUserId())
                .productId(dto.getProductId())
                .quantity(1)
                .build();
            cartItemDAO.save(newItem);
        }
        
        return getCart(dto.getUserId());
    }
    
    @Override
    public Cart getCart(Long userId) {
        List<CartItem> cartItems = cartItemDAO.findByUserId(userId);
        
        // 获取商品详细信息并计算总价
        double totalPrice = 0.0;
        int totalAmount = 0;
        
        for (CartItem item : cartItems) {
            Product product = productDAO.getAllProducts().stream()
                .filter(p -> p.getId().equals(item.getProductId()))
                .findFirst()
                .orElse(null);
            
            if (product != null) {
                totalPrice += product.getPrice() * item.getQuantity();
            }
            totalAmount += item.getQuantity();
        }
        
        return Cart.builder()
            .userId(userId)
            .cartItemList(cartItems)
            .amounts(totalAmount)
            .totalPrice(totalPrice)
            .build();
    }
    
    @Override
    public void clearCart(Long userId) {
        cartItemDAO.clearCart(userId);
    }
    
    @Override
    public Cart removeItem(Long userId, Long productId) {
        cartItemDAO.deleteByUserIdAndProductId(userId, productId);
        return getCart(userId);
    }
    
    @Override
    public Cart updateItemQuantity(Long userId, Long productId, Integer quantity) {
        if (quantity > 0) {
            cartItemDAO.updateQuantity(userId, productId, quantity);
        } else {
            cartItemDAO.deleteByUserIdAndProductId(userId, productId);
        }
        return getCart(userId);
    }
}
