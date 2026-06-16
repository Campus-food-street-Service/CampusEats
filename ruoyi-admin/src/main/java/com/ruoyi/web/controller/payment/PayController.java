package com.ruoyi.web.controller.payment;

import java.util.HashMap;
import java.util.Map;

import com.campuseats.business.payment.service.PayService;
import com.ruoyi.common.annotation.Anonymous;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pay")
public class PayController extends BaseController {

    private final PayService payService;

    public PayController(PayService payService) {
        this.payService = payService;
    }

    @PostMapping("/alipay/h5")
    public AjaxResult alipayH5(@RequestBody Map<String, String> body) {
        return AjaxResult.success(payService.createAlipayH5Pay(body.get("paymentOrderNo")));
    }

    @Anonymous
    @PostMapping("/notify")
    public String notify(HttpServletRequest request) {
        Map<String, String> params = new HashMap<>();
        request.getParameterMap().forEach((key, values) -> {
            if (values != null && values.length > 0) {
                params.put(key, values[0]);
            }
        });
        return payService.handleAlipayNotify(params);
    }
}
