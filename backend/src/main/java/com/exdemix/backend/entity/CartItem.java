package com.exdemix.backend.entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CartItem {
    private Long id;
    private Long userId;
    private String sessionId;
    private Long productId;
    private Integer quantity;
}
