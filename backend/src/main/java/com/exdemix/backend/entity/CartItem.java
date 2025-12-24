package com.exdemix.backend.entity;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CartItem {
    private String name;
    private Long productId;
    private Integer quantity;
    private Double price;
    private String imageUrl;
}
