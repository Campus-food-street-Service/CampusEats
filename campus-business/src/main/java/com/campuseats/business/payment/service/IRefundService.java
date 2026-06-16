package com.campuseats.business.payment.service;

import com.campuseats.business.payment.domain.CeRefundRecord;

/**
 * 退款服务接口 - 待E05退款任务完成后实现
 */
public interface IRefundService {

    CeRefundRecord refundOrder(Long orderId, String reason, String operator);

    CeRefundRecord refundForMerchantReject(Long orderId, String reason, String operator);
}
