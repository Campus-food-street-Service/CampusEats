package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.shop.domain.CeSpec;
import com.campuseats.business.shop.service.CeSpecService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品规格 Controller
 */
@RestController
@RequestMapping("/campus/spec")
public class CeSpecController extends BaseController {

    @Autowired
    private CeSpecService ceSpecService;

    @PreAuthorize("@ss.hasPermi('campus:spec:list')")
    @GetMapping("/list")
    public TableDataInfo list(CeSpec spec) {
        startPage();
        LambdaQueryWrapper<CeSpec> qw = new LambdaQueryWrapper<>();
        qw.eq(spec.getProductId() != null, CeSpec::getProductId, spec.getProductId());
        qw.orderByAsc(CeSpec::getSort);
        List<CeSpec> list = ceSpecService.list(qw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('campus:spec:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(ceSpecService.getById(id));
    }

    @PreAuthorize("@ss.hasPermi('campus:spec:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CeSpec spec) {
        return toAjax(ceSpecService.save(spec));
    }

    @PreAuthorize("@ss.hasPermi('campus:spec:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CeSpec spec) {
        return toAjax(ceSpecService.updateById(spec));
    }

    @PreAuthorize("@ss.hasPermi('campus:spec:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(ceSpecService.removeByIds(List.of(ids)));
    }
}
