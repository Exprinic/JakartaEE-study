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
import java.util.stream.Collectors;

/**
 * 购物车服务实现
 */
public class CartServiceImpl implements CartService {
    /**
     * 购物车项数据访问对象
     */
    private final CartItemDAO cartItemDAO = new CartItemDAOImpl();
    /**
     * 商品数据访问对象
     */
    private final ProductDAO productDAO = new ProductDAOImpl();

    /**
     * 添加商品到购物车
     * @param dto 添加商品信息请求DTO
     * @param userId 用户ID
     */
    @Override
    public void addToCart(AddToCartDTO dto, Long userId) {
        // 检查商品是否已存在于购物车
        CartItem existingItem = cartItemDAO.findByUserIdAndProductId(userId, dto.getProductId());
        
        if (existingItem != null) {
            // 商品已存在，更新数量
            cartItemDAO.updateQuantity(userId, dto.getProductId(), existingItem.getQuantity() + 1);
        } else {
            Product product = productDAO.getProductByProductId(dto.getProductId());
            // 添加新商品
            CartItem newItem = CartItem.builder()
                .name(product.getName())
                .productId(dto.getProductId())
                .quantity(1)
                .price(product.getPrice())
                .imageUrl(product.getImageUrl())
                .build();
            cartItemDAO.save(newItem, userId);
        }
    }

    /**
     * 获取购物车
     * @param userId 用户ID
     * @return 购物车
     */
    @Override
    public Cart getCart(Long userId) {
        List<CartItem> cartItems = cartItemDAO.findByUserId(userId);
        // 获取商品详细信息并计算总价
        double totalPrice = 0.0;
        int totalAmount = 0;
        
        for (CartItem item : cartItems) {
            Product product = productDAO.getProductByProductId(item.getProductId());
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

    /**
     * 清理购物车
     * @param userId 用户ID
     */
    @Override
    public void clearCart(Long userId) {
        cartItemDAO.clearCart(userId);
    }

    /**
     * 删除购物车项
     * @param userId 用户ID
     * @param productId 商品ID
     * @return 购物车
     */
    @Override
    public Cart removeItem(Long userId, Long productId) {
        cartItemDAO.deleteByUserIdAndProductId(userId, productId);
        return getCart(userId);
    }

    /**
     * 更新购物车项数量
     * @param userId 用户ID
     * @param productId 商品ID
     * @param quantity 数量
     * @return 购物车
     */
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
