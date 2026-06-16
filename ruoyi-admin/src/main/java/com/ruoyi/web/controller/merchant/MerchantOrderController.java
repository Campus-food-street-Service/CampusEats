package com.ruoyi.web.controller.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.common.enums.OrderStatusEnum;
import com.campuseats.business.common.statemachine.OrderStateMachine;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.service.CeOrderService;
import com.campuseats.business.payment.service.IRefundService;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.service.CeShopService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 商家订单接口
 */
@RestController
@RequestMapping("/merchant/order")
public class MerchantOrderController extends BaseController {

    @Autowired
    private CeOrderService ceOrderService;

    @Autowired
    private CeShopService ceShopService;

    @Autowired
    private OrderStateMachine orderStateMachine;

    @Autowired
    private IRefundService refundService;

    private CeShop getCurrentShop() {
        Long userId = SecurityUtils.getUserId();
        CeShop shop = ceShopService.getOne(
                new LambdaQueryWrapper<CeShop>().eq(CeShop::getUserId, userId).last("LIMIT 1"));
        if (shop == null) {
            throw new RuntimeException("您不是商家或没有关联店铺");
        }
        return shop;
    }

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String status) {
        try {
            CeShop shop = getCurrentShop();
            startPage();
            LambdaQueryWrapper<CeOrder> qw = new LambdaQueryWrapper<CeOrder>()
                    .eq(CeOrder::getShopId, shop.getId())
                    .orderByDesc(CeOrder::getCreateTime);
            if (status != null && !status.isEmpty()) {
                qw.eq(CeOrder::getStatus, status);
            }
            List<CeOrder> list = ceOrderService.list(qw);
            return getDataTable(list);
        } catch (RuntimeException e) {
            return getDataTable(new ArrayList<>());
        }
    }

    @GetMapping("/{orderId}")
    public AjaxResult detail(@PathVariable Long orderId) {
        CeShop shop = getCurrentShop();
        return success(ceOrderService.getMerchantOrderDetail(shop.getUserId(), orderId));
    }

    @PutMapping("/{orderId}/accept")
    public AjaxResult accept(@PathVariable Long orderId) {
        CeShop shop = getCurrentShop();
        CeOrder order = ceOrderService.getById(orderId);
        if (order == null || !order.getShopId().equals(shop.getId())) {
            return error("订单不存在或不属于您的店铺");
        }
        orderStateMachine.transition(orderId, order.getOrderNo(),
                OrderStatusEnum.PAID, OrderStatusEnum.ACCEPTED);
        return success("接单成功");
    }

    @PutMapping("/{orderId}/reject")
    public AjaxResult reject(@PathVariable Long orderId, @RequestBody(required = false) Map<String, String> body) {
        CeShop shop = getCurrentShop();
        CeOrder order = ceOrderService.getById(orderId);
        if (order == null || !order.getShopId().equals(shop.getId())) {
            return error("订单不存在或不属于您的店铺");
        }
        orderStateMachine.transition(orderId, order.getOrderNo(),
                OrderStatusEnum.PAID, OrderStatusEnum.CANCELLED);
        String reason = (body != null) ? body.get("reason") : null;
        refundService.refundForMerchantReject(orderId, reason != null ? reason : "商家拒单", getUsername());
        return success("已拒单并退款");
    }

    @PutMapping("/{orderId}/prepare")
    public AjaxResult prepare(@PathVariable Long orderId) {
        CeShop shop = getCurrentShop();
        CeOrder order = ceOrderService.getById(orderId);
        if (order == null || !order.getShopId().equals(shop.getId())) {
            return error("订单不存在或不属于您的店铺");
        }
        orderStateMachine.transition(orderId, order.getOrderNo(),
                OrderStatusEnum.ACCEPTED, OrderStatusEnum.DELIVERING);
        return success("开始制作");
    }

    @PutMapping("/{orderId}/ready")
    public AjaxResult ready(@PathVariable Long orderId) {
        return success("出餐成功，等待骑手取餐");
    }
}
