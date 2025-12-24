package com.exdemix.backend.converter;

import com.exdemix.backend.entity.Product;
import com.exdemix.backend.entity.vo.ProductResponseVO;
import com.exdemix.backend.entity.vo.ProductListResponseVO;

import java.util.List;

public class ProductConverter {
    public static ProductResponseVO toProductVO(Product product){
        if (product!=null) {
            return ProductResponseVO.builder()
                    .id(product.getId())
                    .name(product.getName())
                    .price(product.getPrice())
                    .description(product.getDescription())
                    .imageUrl(product.getImageUrl())
                    .build();
        } else {
            return null;
        }
    }

    public static ProductListResponseVO toProductListVO(List<ProductResponseVO> productList, String message){
        if(productList!=null){
            return ProductListResponseVO.builder()
                    .products(productList)
                    .message(message)
                    .build();
        }
        return null;
    }

    public static ProductListResponseVO ListToProductListVO(List<Product> productList, String message){
        if(productList!=null){
            return ProductListResponseVO.builder()
                    .products(productList.stream().map(ProductConverter::toProductVO).toList())
                    .message(message)
                    .build();
        }
        return null;
    }
}
