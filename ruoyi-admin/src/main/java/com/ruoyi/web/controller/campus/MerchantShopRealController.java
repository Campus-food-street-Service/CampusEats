package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.service.CeShopService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/merchant/shop")
public class MerchantShopRealController extends BaseController {

    @Autowired
    private CeShopService ceShopService;

    @GetMapping
    public AjaxResult getShop() {
        Long userId = SecurityUtils.getUserId();
        CeShop shop = ceShopService.getOne(
                new LambdaQueryWrapper<CeShop>().eq(CeShop::getUserId, userId).last("LIMIT 1"));
        return success(shop != null ? shop : new CeShop());
    }

    @PutMapping
    public AjaxResult updateShop(@RequestBody CeShop shop) {
        return toAjax(ceShopService.updateById(shop));
    }

    @PutMapping("/status")
    public AjaxResult updateStatus(@RequestBody CeShop shop) {
        CeShop update = new CeShop();
        update.setId(shop.getId());
        update.setStatus(shop.getStatus());
        return toAjax(ceShopService.updateById(update));
    }
}
