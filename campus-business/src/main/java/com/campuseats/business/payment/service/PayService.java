package com.campuseats.business.payment.service;

import java.util.Map;

public interface PayService {

    Map<String, Object> createAlipayH5Pay(String paymentOrderNo);

    String handleAlipayNotify(Map<String, String> params);
}
