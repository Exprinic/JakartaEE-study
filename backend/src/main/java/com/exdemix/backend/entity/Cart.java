package com.exdemix.backend.entity;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class Cart {
    private List<CartItem> cartItemList;
    private Long userId;
    private Integer amounts;
    private Double totalPrice;
}
