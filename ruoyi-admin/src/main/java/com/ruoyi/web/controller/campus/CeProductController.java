package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.shop.domain.CeProduct;
import com.campuseats.business.shop.service.CeProductService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品管理 Controller
 */
@RestController
@RequestMapping("/campus/product")
public class CeProductController extends BaseController {

    @Autowired
    private CeProductService ceProductService;

    @PreAuthorize("@ss.hasPermi('campus:product:list')")
    @GetMapping("/list")
    public TableDataInfo list(CeProduct product) {
        startPage();
        LambdaQueryWrapper<CeProduct> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.isNotEmpty(product.getName()), CeProduct::getName, product.getName());
        qw.eq(product.getShopId() != null, CeProduct::getShopId, product.getShopId());
        qw.eq(product.getMenuGroupId() != null, CeProduct::getMenuGroupId, product.getMenuGroupId());
        qw.eq(product.getStatus() != null, CeProduct::getStatus, product.getStatus());
        qw.orderByAsc(CeProduct::getSort);
        List<CeProduct> list = ceProductService.list(qw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('campus:product:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(ceProductService.getById(id));
    }

    @PreAuthorize("@ss.hasPermi('campus:product:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CeProduct product) {
        return toAjax(ceProductService.save(product));
    }

    @PreAuthorize("@ss.hasPermi('campus:product:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CeProduct product) {
        return toAjax(ceProductService.updateById(product));
    }

    @PreAuthorize("@ss.hasPermi('campus:product:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(ceProductService.removeByIds(List.of(ids)));
    }
}
