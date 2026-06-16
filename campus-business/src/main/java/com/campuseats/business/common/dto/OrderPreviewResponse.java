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
public class OrderPreviewResponse {

    private List<ShopPreview> shops;
    private BigDecimal totalAmount;
    private BigDecimal deliveryFee;
    private BigDecimal discountAmount;
    private BigDecimal payAmount;
    private Integer totalQuantity;
    private AddressSnapshot defaultAddress;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ShopPreview {
        private Long shopId;
        private String shopName;
        private String shopLogo;
        private List<ItemPreview> items;
        private BigDecimal shopTotal;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ItemPreview {
        private Long cartId;
        private Long productId;
        private String productName;
        private String productImage;
        private Long skuId;
        private String skuName;
        private String specCombination;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subtotal;
        private Boolean onSale;
        private Boolean stockAvailable;
        private Boolean priceChanged;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AddressSnapshot {
        private Long addressId;
        private String contactName;
        private String contactPhone;
        private String fullAddress;
    }
}
