package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.shop.domain.CeSku;
import com.campuseats.business.shop.service.CeSkuService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * SKU 管理 Controller
 */
@RestController
@RequestMapping("/campus/sku")
public class CeSkuController extends BaseController {

    @Autowired
    private CeSkuService ceSkuService;

    @PreAuthorize("@ss.hasPermi('campus:sku:list')")
    @GetMapping("/list")
    public TableDataInfo list(CeSku sku) {
        startPage();
        LambdaQueryWrapper<CeSku> qw = new LambdaQueryWrapper<>();
        qw.eq(sku.getProductId() != null, CeSku::getProductId, sku.getProductId());
        qw.eq(sku.getStatus() != null, CeSku::getStatus, sku.getStatus());
        List<CeSku> list = ceSkuService.list(qw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('campus:sku:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(ceSkuService.getById(id));
    }

    @PreAuthorize("@ss.hasPermi('campus:sku:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CeSku sku) {
        return toAjax(ceSkuService.save(sku));
    }

    @PreAuthorize("@ss.hasPermi('campus:sku:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CeSku sku) {
        return toAjax(ceSkuService.updateById(sku));
    }

    @PreAuthorize("@ss.hasPermi('campus:sku:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(ceSkuService.removeByIds(List.of(ids)));
    }
}
