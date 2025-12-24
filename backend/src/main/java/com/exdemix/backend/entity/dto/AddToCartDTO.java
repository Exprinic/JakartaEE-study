package com.exdemix.backend.entity.dto;

import lombok.Data;

@Data
public class AddToCartDTO {
    private Long userId;
    private Long productId;
}
