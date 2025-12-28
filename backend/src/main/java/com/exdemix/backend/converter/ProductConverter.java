package com.exdemix.backend.converter;

import com.exdemix.backend.entity.Product;
import com.exdemix.backend.entity.vo.ProductResponseVO;
import com.exdemix.backend.entity.vo.ProductListResponseVO;

import java.util.List;

/**
 * 产品相关类转换器
 */
public class ProductConverter {
    /**
     * 将产品实体转换为产品响应视图对象
     * @param product 产品实体
     * @return 产品响应视图对象
     */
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
    /**
     * 将产品响应视图对象列表转换为产品列表响应视图对象
     * @param productList 产品响应视图对象列表
     * @param message 响应消息
     * @return 产品列表响应视图对象
     */
    public static ProductListResponseVO toProductListVO(List<ProductResponseVO> productList, String message){
        if(productList!=null){
            return ProductListResponseVO.builder()
                    .products(productList)
                    .message(message)
                    .build();
        }
        return null;
    }
    /**
     * 将产品实体列表转换为产品列表响应视图对象
     * @param productList 产品实体列表
     * @param message 响应消息
     * @return 产品列表响应视图对象
     */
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
