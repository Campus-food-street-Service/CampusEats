package com.ruoyi.web.controller.student;

import com.campuseats.business.cart.service.CeCartService;
import com.campuseats.business.common.dto.CartAddRequest;
import com.campuseats.business.common.dto.CartUpdateRequest;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 学生端购物车接口
 */
@RestController
@RequestMapping("/api/cart")
public class CartController extends BaseController {

    @Autowired
    private CeCartService cartService;

    @GetMapping
    public AjaxResult list() {
        return success(cartService.listCart(SecurityUtils.getUserId()));
    }

    @PostMapping
    public AjaxResult add(@RequestBody CartAddRequest request) {
        return success(cartService.addItem(SecurityUtils.getUserId(), request));
    }

    @PutMapping("/{cartId}")
    public AjaxResult update(@PathVariable Long cartId, @RequestBody CartUpdateRequest request) {
        return success(cartService.updateItem(SecurityUtils.getUserId(), cartId, request));
    }

    @DeleteMapping("/{cartId}")
    public AjaxResult delete(@PathVariable Long cartId) {
        cartService.deleteItem(SecurityUtils.getUserId(), cartId);
        return success();
    }

    @DeleteMapping("/clear")
    public AjaxResult clear() {
        cartService.clearCart(SecurityUtils.getUserId());
        return success();
    }

    @PutMapping("/selectAll")
    public AjaxResult selectAll(@RequestParam Boolean selected) {
        cartService.selectAll(SecurityUtils.getUserId(), selected);
        return success();
    }
}
