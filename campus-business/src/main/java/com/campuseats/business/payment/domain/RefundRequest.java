package com.campuseats.business.payment.domain;

import lombok.Data;

@Data
public class RefundRequest {

    /** 退款原因 */
    private String reason;
}
