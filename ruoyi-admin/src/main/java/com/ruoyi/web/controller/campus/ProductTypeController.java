package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.producttype.domain.CeProductType;
import com.campuseats.business.producttype.service.CeProductTypeService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/campus/product-type")
public class ProductTypeController extends BaseController {

    @Autowired
    private CeProductTypeService ceProductTypeService;

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String name) {
        startPage();
        LambdaQueryWrapper<CeProductType> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.isNotEmpty(name), CeProductType::getName, name);
        List<CeProductType> list = ceProductTypeService.list(qw);
        return getDataTable(list);
    }

    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return AjaxResult.success(ceProductTypeService.getById(id));
    }

    @PostMapping
    public AjaxResult add(@RequestBody CeProductType productType) {
        return toAjax(ceProductTypeService.addProductType(productType));
    }

    @PutMapping
    public AjaxResult edit(@RequestBody CeProductType productType) {
        return toAjax(ceProductTypeService.updateProductType(productType));
    }

    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(ceProductTypeService.removeByIds(Arrays.asList(ids)));
    }
}
