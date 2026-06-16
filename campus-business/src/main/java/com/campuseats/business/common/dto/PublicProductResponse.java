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
public class PublicProductResponse {

    private Long id;
    private Long shopId;
    private String shopName;
    private String shopLogo;
    private Long menuGroupId;
    private String categoryName;
    private String name;
    private String description;
    private String image;
    private BigDecimal price;
    private Integer sortOrder;
    private List<SpecGroupResponse> specGroups;
    private List<PublicSkuResponse> skus;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PublicSkuResponse {
        private Long id;
        private String name;
        private BigDecimal price;
        private BigDecimal originalPrice;
        private Integer stock;
        private Boolean outOfStock;
        private String specCombination;
    }
}
