package com.campuseats.business.order.domain;

import lombok.Data;

@Data
public class RejectOrderRequest {

    /** 拒单原因 */
    private String reason;
}
