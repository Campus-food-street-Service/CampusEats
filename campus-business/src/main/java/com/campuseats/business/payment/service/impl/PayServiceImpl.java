package com.campuseats.business.payment.service.impl;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.mapper.CeOrderMapper;
import com.campuseats.business.payment.config.AlipayConfig;
import com.campuseats.business.payment.domain.CePayment;
import com.campuseats.business.payment.mapper.CePaymentMapper;
import com.campuseats.business.payment.service.PayService;
import com.ruoyi.common.exception.ServiceException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class PayServiceImpl implements PayService {

    private static final int ORDER_STATUS_WAIT_PAY = 0;
    private static final int ORDER_STATUS_PAID = 1;
    private static final int PAY_CHANNEL_ALIPAY = 1;
    private static final int PAY_STATUS_WAIT = 0;
    private static final int PAY_STATUS_SUCCESS = 1;
    private static final String TRADE_SUCCESS = "TRADE_SUCCESS";
    private static final String TRADE_FINISHED = "TRADE_FINISHED";

    private static final String PAYMENT_ORDER_KEY_PREFIX = "payment_order:";

    private final CeOrderMapper orderMapper;
    private final CePaymentMapper paymentMapper;
    private final AlipayConfig alipayConfig;
    private final StringRedisTemplate redisTemplate;
    private final com.campuseats.business.common.statemachine.OrderStateMachine orderStateMachine;

    public PayServiceImpl(CeOrderMapper orderMapper, CePaymentMapper paymentMapper, AlipayConfig alipayConfig, StringRedisTemplate redisTemplate, com.campuseats.business.common.statemachine.OrderStateMachine orderStateMachine) {
        this.orderMapper = orderMapper;
        this.paymentMapper = paymentMapper;
        this.alipayConfig = alipayConfig;
        this.redisTemplate = redisTemplate;
        this.orderStateMachine = orderStateMachine;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> createAlipayH5Pay(String paymentOrderNo) {
        if (!StringUtils.hasText(paymentOrderNo)) {
            throw new ServiceException("支付单号不能为空");
        }

        List<CeOrder> orders = getOrdersByPaymentNo(paymentOrderNo);
        if (orders.isEmpty()) {
            throw new ServiceException("支付单不存在或已过期");
        }

        BigDecimal totalPayAmount = orders.stream()
                .map(this::payAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (alipayConfig.isMockEnabled()) {
            for (CeOrder order : orders) {
                CePayment payment = ensurePayment(order);
                markPaid(order, payment, "MOCK-" + payment.getPaymentNo());
            }
            String firstOrderNo = orders.get(0).getOrderNo();
            CePayment firstPayment = paymentMapper.selectOne(
                    new LambdaQueryWrapper<CePayment>().eq(CePayment::getOrderId, orders.get(0).getId()).last("limit 1"));
            String firstPaymentNo = firstPayment != null ? firstPayment.getPaymentNo() : "unknown";
            return paymentResult(firstOrderNo, firstPaymentNo, true, "mock模式支付成功", null);
        }
        CeOrder firstOrder = orders.get(0);
        CePayment firstPayment = ensurePayment(firstOrder);
        String formHtml = buildAlipayForm(firstOrder, firstPayment);
        return paymentResult(firstOrder.getOrderNo(), firstPayment.getPaymentNo(), false, "支付宝H5支付表单创建成功", formHtml);
    }

    private List<CeOrder> getOrdersByPaymentNo(String paymentOrderNo) {
        String key = PAYMENT_ORDER_KEY_PREFIX + paymentOrderNo;
        String orderIdsJson = redisTemplate.opsForValue().get(key);
        if (!StringUtils.hasText(orderIdsJson)) {
            return List.of();
        }
        List<Long> orderIds = JSON.parseArray(orderIdsJson, Long.class);
        if (orderIds == null || orderIds.isEmpty()) {
            return List.of();
        }
        return orderMapper.selectBatchIds(orderIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String handleAlipayNotify(Map<String, String> params) {
        if (alipayConfig.isMockEnabled()) {
            return "success";
        }
        if (!verifyAlipayNotify(params)) {
            return "failure";
        }
        if (StringUtils.hasText(alipayConfig.getAppId()) && !alipayConfig.getAppId().equals(params.get("app_id"))) {
            return "failure";
        }
        String tradeStatus = params.get("trade_status");
        if (!TRADE_SUCCESS.equals(tradeStatus) && !TRADE_FINISHED.equals(tradeStatus)) {
            return "success";
        }
        String orderNo = params.get("out_trade_no");
        CeOrder order = selectOrder(orderNo);
        if (!amountMatches(order, params.get("total_amount"))) {
            return "failure";
        }
        CePayment payment = ensurePayment(order);
        markPaid(order, payment, params.get("trade_no"));
        return "success";
    }

    private CeOrder selectOrder(String orderNo) {
        CeOrder order = orderMapper.selectOne(new LambdaQueryWrapper<CeOrder>().eq(CeOrder::getOrderNo, orderNo).last("limit 1"));
        if (order == null) {
            throw new ServiceException("订单不存在");
        }
        return order;
    }

    private CePayment ensurePayment(CeOrder order) {
        CePayment payment = paymentMapper.selectOne(new LambdaQueryWrapper<CePayment>().eq(CePayment::getOrderNo, order.getOrderNo()).last("limit 1"));
        if (payment != null) {
            return payment;
        }
        Date now = new Date();
        payment = new CePayment();
        payment.setPaymentNo("PAY" + System.currentTimeMillis() + order.getId());
        payment.setOrderId(order.getId());
        payment.setOrderNo(order.getOrderNo());
        payment.setUserId(order.getUserId());
        payment.setPayChannel(PAY_CHANNEL_ALIPAY);
        payment.setPayStatus(PAY_STATUS_WAIT);
        payment.setPayAmount(payAmount(order));
        payment.setCreateTime(now);
        payment.setUpdateTime(now);
        paymentMapper.insert(payment);
        return payment;
    }

    private void markPaid(CeOrder order, CePayment payment, String transactionId) {
        Date now = new Date();
        paymentMapper.update(null, new LambdaUpdateWrapper<CePayment>()
            .eq(CePayment::getPaymentId, payment.getPaymentId())
            .ne(CePayment::getPayStatus, PAY_STATUS_SUCCESS)
            .set(CePayment::getPayStatus, PAY_STATUS_SUCCESS)
            .set(CePayment::getTransactionId, transactionId)
            .set(CePayment::getPayTime, now)
            .set(CePayment::getUpdateTime, now));

        // 走状态机，触发事件（通知、配送等监听器）
        orderStateMachine.transition(order.getId(), order.getOrderNo(),
                com.campuseats.business.common.enums.OrderStatusEnum.PENDING_PAY,
                com.campuseats.business.common.enums.OrderStatusEnum.PAID);
    }

    private Map<String, Object> paymentResult(String orderNo, String paymentNo, boolean mock, String message, String formHtml) {
        Map<String, Object> result = new HashMap<>();
        result.put("orderNo", orderNo);
        result.put("paymentNo", paymentNo);
        result.put("mock", mock);
        result.put("message", message);
        if (formHtml != null) {
            result.put("formHtml", formHtml);
            result.put("gatewayUrl", alipayConfig.getGatewayUrl());
        }
        return result;
    }

    private String buildAlipayForm(CeOrder order, CePayment payment) {
        validateSandboxConfig();
        Map<String, String> params = new TreeMap<>();
        params.put("app_id", alipayConfig.getAppId());
        params.put("method", "alipay.trade.wap.pay");
        params.put("format", alipayConfig.getFormat());
        params.put("charset", alipayConfig.getCharset());
        params.put("sign_type", alipayConfig.getSignType());
        params.put("timestamp", new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        params.put("version", "1.0");
        params.put("notify_url", alipayConfig.getNotifyUrl());
        if (StringUtils.hasText(alipayConfig.getReturnUrl())) {
            params.put("return_url", alipayConfig.getReturnUrl());
        }
        params.put("biz_content", buildBizContent(order, payment));
        params.put("sign", sign(params));
        return buildAutoSubmitForm(params);
    }

    private String buildBizContent(CeOrder order, CePayment payment) {
        return "{"
            + quote("out_trade_no") + ":" + quote(payment.getOrderNo()) + ","
            + quote("total_amount") + ":" + quote(payAmount(order).toPlainString()) + ","
            + quote("subject") + ":" + quote(alipayConfig.getSubjectPrefix() + order.getOrderNo()) + ","
            + quote("product_code") + ":" + quote(alipayConfig.getProductCode())
            + "}";
    }

    private String buildAutoSubmitForm(Map<String, String> params) {
        StringBuilder form = new StringBuilder();
        form.append("<form id=\"alipay_submit\" name=\"alipay_submit\" action=\"")
            .append(escapeHtml(alipayConfig.getGatewayUrl())).append("\" method=\"POST\">");
        params.forEach((key, value) -> form.append("<input type=\"hidden\" name=\"")
            .append(escapeHtml(key)).append("\" value=\"").append(escapeHtml(value)).append("\"/>"));
        form.append("<input type=\"submit\" value=\"支付宝支付\" style=\"display:none;\"/>")
            .append("</form><script>document.forms['alipay_submit'].submit();</script>");
        return form.toString();
    }

    private boolean verifyAlipayNotify(Map<String, String> params) {
        try {
            if (!StringUtils.hasText(alipayConfig.getAlipayPublicKey()) || !StringUtils.hasText(params.get("sign"))) {
                return false;
            }
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initVerify(readPublicKey(alipayConfig.getAlipayPublicKey()));
            signature.update(canonicalize(params, true).getBytes(StandardCharsets.UTF_8));
            return signature.verify(Base64.getDecoder().decode(params.get("sign")));
        } catch (Exception e) {
            return false;
        }
    }

    private String sign(Map<String, String> params) {
        try {
            Signature signature = Signature.getInstance("SHA256withRSA");
            signature.initSign(readPrivateKey(alipayConfig.getMerchantPrivateKey()));
            signature.update(canonicalize(params, false).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(signature.sign());
        } catch (Exception e) {
            throw new ServiceException("支付宝支付签名失败");
        }
    }

    private String canonicalize(Map<String, String> params, boolean notify) {
        List<String> pairs = new ArrayList<>();
        new TreeMap<>(params).forEach((key, value) -> {
            if (!StringUtils.hasText(value) || "sign".equals(key) || (notify && "sign_type".equals(key))) {
                return;
            }
            pairs.add(key + "=" + value);
        });
        return String.join("&", pairs);
    }

    private PrivateKey readPrivateKey(String key) throws Exception {
        byte[] bytes = Base64.getDecoder().decode(cleanPem(key));
        return KeyFactory.getInstance("RSA").generatePrivate(new PKCS8EncodedKeySpec(bytes));
    }

    private PublicKey readPublicKey(String key) throws Exception {
        byte[] bytes = Base64.getDecoder().decode(cleanPem(key));
        return KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(bytes));
    }

    private String cleanPem(String key) {
        return key.replace("-----BEGIN PRIVATE KEY-----", "")
            .replace("-----END PRIVATE KEY-----", "")
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replaceAll("\\s", "");
    }

    private void validateSandboxConfig() {
        if (!StringUtils.hasText(alipayConfig.getAppId())
            || !StringUtils.hasText(alipayConfig.getMerchantPrivateKey())
            || !StringUtils.hasText(alipayConfig.getAlipayPublicKey())
            || !StringUtils.hasText(alipayConfig.getNotifyUrl())) {
            throw new ServiceException("支付宝沙箱配置不完整");
        }
    }

    private BigDecimal payAmount(CeOrder order) {
        if (order.getPayAmount() != null) {
            return order.getPayAmount();
        }
        return order.getTotalAmount() != null ? order.getTotalAmount() : BigDecimal.ZERO;
    }

    private boolean amountMatches(CeOrder order, String amount) {
        if (!StringUtils.hasText(amount)) {
            return false;
        }
        try {
            return payAmount(order).compareTo(new BigDecimal(amount)) == 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    private String quote(String value) {
        return "\"" + value.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
    }

    private String escapeHtml(String value) {
        return value == null ? "" : value.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
