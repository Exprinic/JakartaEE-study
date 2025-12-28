package com.exdemix.backend.entity;

import lombok.Builder;
import lombok.Data;

/**
 * 购物车项实体类
 */
@Data
@Builder
public class CartItem {
    private String name;
    private Long productId;
    private Integer quantity;
    private Double price;
    private String imageUrl;
}
