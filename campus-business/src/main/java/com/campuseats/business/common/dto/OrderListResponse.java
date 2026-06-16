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
public class OrderListResponse {

    private List<OrderSummary> records;
    private long total;
    private long page;
    private long size;
    private long pages;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderSummary {
        private Long id;
        private String orderNo;
        private Long userId;
        private String contactName;
        private Long shopId;
        private String shopName;
        private String shopLogo;
        private BigDecimal totalAmount;
        private BigDecimal deliveryFee;
        private BigDecimal payAmount;
        private String status;
        private String remark;
        private LocalDateTime createTime;
        private List<OrderResponse.OrderItemResponse> items;
    }
}
