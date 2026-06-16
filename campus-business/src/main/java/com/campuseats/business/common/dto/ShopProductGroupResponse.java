package com.campuseats.business.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ShopProductGroupResponse {

    private Long shopId;
    private String shopName;
    private String shopLogo;
    private String shopDescription;
    private String businessStatus;
    private List<CategoryProductGroup> categories;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategoryProductGroup {
        private Long menuGroupId;
        private String categoryName;
        private Integer sortOrder;
        private List<PublicProductResponse> products;
    }
}
