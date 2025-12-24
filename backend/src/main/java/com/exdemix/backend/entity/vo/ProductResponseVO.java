package com.exdemix.backend.entity.vo;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ProductResponseVO {
    private Long id;
    private String name;
    private Double price;
    private String description;
    private String imageUrl;
}
