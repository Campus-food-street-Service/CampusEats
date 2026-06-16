package com.campuseats.business.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartListResponse {

    private List<ShopCartGroup> shops;
    private Integer totalQuantity;
    private Integer selectedQuantity;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShopCartGroup {
        private Long shopId;
        private String shopName;
        private String shopLogo;
        private List<CartItemResponse> items;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CartItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private String productImage;
        private Long skuId;
        private String skuName;
        private String specCombination;
        private Integer quantity;
        private Boolean selected;

        private BigDecimal currentPrice;
        private BigDecimal addedPrice;
        private Boolean priceChanged;

        private Integer currentStock;
        private Boolean outOfStock;

        private Boolean productOnSale;
    }
}
