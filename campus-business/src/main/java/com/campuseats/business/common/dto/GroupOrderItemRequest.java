package com.campuseats.business.common.dto;

import lombok.Data;

@Data
public class GroupOrderItemRequest {
    private Long productId;
    private Long skuId;
    private Integer quantity;
}
