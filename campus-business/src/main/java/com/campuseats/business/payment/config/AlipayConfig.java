package com.campuseats.business.payment.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "campus.pay.alipay")
public class AlipayConfig {

    /** mock模式默认开启，方便开发测试。 */
    private boolean mockEnabled = true;

    private String gatewayUrl = "https://openapi-sandbox.dl.alipaydev.com/gateway.do";

    private String appId;

    private String merchantPrivateKey;

    private String alipayPublicKey;

    private String notifyUrl;

    private String returnUrl;
    private String charset = "UTF-8";
    private String format = "JSON";
    private String signType = "RSA2";
    private String productCode = "QUICK_WAP_WAY";
    private String subjectPrefix = "CampusEats订单";
}
