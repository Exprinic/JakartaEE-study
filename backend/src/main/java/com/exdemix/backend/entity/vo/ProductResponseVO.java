package com.exdemix.backend.entity.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 商品响应数据
 */
@Data
@Builder
public class ProductResponseVO {
    private Long id;
    private String name;
    private Double price;
    private String description;
    private String imageUrl;
}
