package com.campuseats.business.common.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartAddRequest {

    @NotNull(message = "商品ID不能为空")
    private Long productId;

    private Long skuId;

    @Min(value = 1, message = "数量不能小于1")
    @Builder.Default
    private Integer quantity = 1;
}
