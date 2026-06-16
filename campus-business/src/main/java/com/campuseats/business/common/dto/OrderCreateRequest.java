package com.campuseats.business.common.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreateRequest {

    @NotNull(message = "地址ID不能为空")
    private Long addressId;

    private String remark;

    private java.util.List<Long> cartItemIds;

    private Long userCouponId;

    private java.math.BigDecimal couponDiscount;
}
