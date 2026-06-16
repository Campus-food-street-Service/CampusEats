package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.shoptype.domain.CeShopType;
import com.campuseats.business.shoptype.service.CeShopTypeService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/campus/shop-type")
public class ShopTypeController extends BaseController {

    @Autowired
    private CeShopTypeService ceShopTypeService;

    @GetMapping("/list")
    public TableDataInfo list(@RequestParam(required = false) String name) {
        startPage();
        LambdaQueryWrapper<CeShopType> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.isNotEmpty(name), CeShopType::getName, name);
        List<CeShopType> list = ceShopTypeService.list(qw);
        return getDataTable(list);
    }

    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return AjaxResult.success(ceShopTypeService.getById(id));
    }

    @PostMapping
    public AjaxResult add(@RequestBody CeShopType shopType) {
        return toAjax(ceShopTypeService.addShopType(shopType));
    }

    @PutMapping
    public AjaxResult edit(@RequestBody CeShopType shopType) {
        return toAjax(ceShopTypeService.updateShopType(shopType));
    }

    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(ceShopTypeService.deleteByIds(ids));
    }
}
