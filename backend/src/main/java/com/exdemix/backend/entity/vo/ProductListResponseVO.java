package com.exdemix.backend.entity.vo;

import lombok.Builder;
import lombok.Data;

import java.util.List;

/**
 * 商品列表响应
 */
@Data
@Builder
public class ProductListResponseVO {
    private List<ProductResponseVO> products;
    private String message;
}
