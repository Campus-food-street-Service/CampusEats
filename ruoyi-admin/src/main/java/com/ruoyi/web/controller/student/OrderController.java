package com.ruoyi.web.controller.student;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.cart.service.CeCartService;
import com.campuseats.business.common.dto.CartAddRequest;
import com.campuseats.business.common.dto.OrderCreateRequest;
import com.campuseats.business.common.enums.OrderStatusEnum;
import com.campuseats.business.common.statemachine.OrderStateMachine;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.domain.CeOrderItem;
import com.campuseats.business.order.mapper.CeOrderItemMapper;
import com.campuseats.business.order.service.CeOrderService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/order")
public class OrderController extends BaseController {

    @Autowired
    private CeOrderService ceOrderService;

    @Autowired
    private OrderStateMachine orderStateMachine;

    @Autowired
    private CeCartService cartService;

    @Autowired
    private CeOrderItemMapper orderItemMapper;

    @PostMapping("/preview")
    public AjaxResult preview() {
        return success(ceOrderService.preview(SecurityUtils.getUserId()));
    }

    @PostMapping
    public AjaxResult create(@RequestBody OrderCreateRequest request) {
        return success(ceOrderService.createOrder(SecurityUtils.getUserId(), request));
    }

    @GetMapping("/list")
    public AjaxResult list(@RequestParam(required = false) String status,
                           @RequestParam(defaultValue = "1") int page,
                           @RequestParam(defaultValue = "10") int size) {
        return success(ceOrderService.listStudentOrders(SecurityUtils.getUserId(), status, page, size));
    }

    @GetMapping("/{orderId}")
    public AjaxResult detail(@PathVariable Long orderId) {
        return success(ceOrderService.getStudentOrderDetail(SecurityUtils.getUserId(), orderId));
    }

    @org.springframework.transaction.annotation.Transactional
    @PostMapping("/{orderId}/confirm")
    public AjaxResult confirm(@PathVariable Long orderId) {
        CeOrder order = ceOrderService.getById(orderId);
        if (order == null || !order.getUserId().equals(SecurityUtils.getUserId())) {
            return error("订单不存在");
        }
        orderStateMachine.transition(orderId, order.getOrderNo(),
                OrderStatusEnum.DELIVERING, OrderStatusEnum.COMPLETED);
        return success("确认收货成功");
    }

    @org.springframework.transaction.annotation.Transactional
    @PostMapping("/{orderId}/cancel")
    public AjaxResult cancel(@PathVariable Long orderId) {
        CeOrder order = ceOrderService.getById(orderId);
        if (order == null || !order.getUserId().equals(SecurityUtils.getUserId())) {
            return error("订单不存在");
        }
        orderStateMachine.transition(orderId, order.getOrderNo(),
                OrderStatusEnum.PENDING_PAY, OrderStatusEnum.CANCELLED);
        return success("订单已取消");
    }

    @org.springframework.transaction.annotation.Transactional
    @PostMapping("/{orderId}/pay")
    public AjaxResult mockPay(@PathVariable Long orderId) {
        CeOrder order = ceOrderService.getById(orderId);
        if (order == null || !order.getUserId().equals(SecurityUtils.getUserId())) {
            return error("订单不存在");
        }
        orderStateMachine.transition(orderId, order.getOrderNo(),
                OrderStatusEnum.PENDING_PAY, OrderStatusEnum.PAID);
        return success("模拟支付成功");
    }

    @PostMapping("/{orderId}/reorder")
    public AjaxResult reorder(@PathVariable Long orderId) {
        Long userId = SecurityUtils.getUserId();
        CeOrder order = ceOrderService.getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) {
            return error("订单不存在");
        }
        java.util.List<CeOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<CeOrderItem>().eq(CeOrderItem::getOrderId, orderId));
        int added = 0;
        for (CeOrderItem item : items) {
            try {
                CartAddRequest req = new CartAddRequest();
                req.setProductId(item.getProductId());
                req.setSkuId(item.getSkuId());
                req.setQuantity(item.getQuantity());
                cartService.addItem(userId, req);
                added++;
            } catch (Exception ignored) {}
        }
        return success("已加入" + added + "件商品到购物车");
    }
}
