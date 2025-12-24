package com.exdemix.backend.service;

import com.exdemix.backend.entity.Cart;
import com.exdemix.backend.entity.dto.AddToCartDTO;

public interface CartService {
    Cart addToCart(AddToCartDTO dto);
    Cart getCart(Long userId);
    void clearCart(Long userId);

    Cart removeItem(Long userId, Long productId);

    Cart updateItemQuantity(Long userId, Long productId, Integer quantity);
}

