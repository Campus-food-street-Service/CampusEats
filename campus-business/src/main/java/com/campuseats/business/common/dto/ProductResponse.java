package com.campuseats.business.common.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse {

    private Long id;
    private Long shopId;
    private Long menuGroupId;
    private String categoryName;
    private String name;
    private String description;
    private String image;
    private BigDecimal price;
    private String status;
    private Integer sortOrder;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<SpecGroupResponse> specGroups;
    private List<SkuResponse> skus;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkuResponse {
        private Long id;
        private String name;
        private BigDecimal price;
        private BigDecimal originalPrice;
        private Integer stock;
        private String status;
        private Integer sortOrder;
        private String specCombination;
        private LocalDateTime createTime;
        private LocalDateTime updateTime;
    }
}
