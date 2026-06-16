package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.service.CeShopService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/campus/shop")
public class CeShopController extends BaseController {

    @Autowired
    private CeShopService ceShopService;

    @PreAuthorize("@ss.hasPermi('campus:shop:list')")
    @GetMapping("/list")
    public TableDataInfo list(CeShop shop) {
        startPage();
        LambdaQueryWrapper<CeShop> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.isNotEmpty(shop.getName()), CeShop::getName, shop.getName());
        qw.eq(shop.getStatus() != null, CeShop::getStatus, shop.getStatus());
        qw.orderByDesc(CeShop::getCreateTime);
        List<CeShop> list = ceShopService.list(qw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('campus:shop:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(ceShopService.getById(id));
    }

    @PreAuthorize("@ss.hasPermi('campus:shop:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CeShop shop) {
        return toAjax(ceShopService.save(shop));
    }

    @PreAuthorize("@ss.hasPermi('campus:shop:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CeShop shop) {
        return toAjax(ceShopService.updateById(shop));
    }

    @PreAuthorize("@ss.hasPermi('campus:shop:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(ceShopService.removeByIds(List.of(ids)));
    }

    @PreAuthorize("@ss.hasPermi('campus:shop:edit')")
    @PutMapping("/audit/{id}")
    public AjaxResult audit(@PathVariable Long id, @RequestBody Map<String, Object> params) {
        Integer status = (Integer) params.get("status");
        String rejectReason = (String) params.get("rejectReason");
        if (status == null) {
            return error("审核状态不能为空");
        }
        if (status == 2 && StringUtils.isEmpty(rejectReason)) {
            return error("拒绝原因不能为空");
        }
        CeShop shop = ceShopService.getById(id);
        if (shop == null) {
            return error("店铺不存在");
        }
        shop.setStatus(status);
        shop.setRejectReason(status == 2 ? rejectReason : null);
        return toAjax(ceShopService.updateById(shop));
    }
}
