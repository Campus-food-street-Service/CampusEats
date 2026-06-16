package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.menugroup.domain.CeMenuGroup;
import com.campuseats.business.menugroup.service.CeMenuGroupService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/campus/menu-group")
public class MenuGroupController extends BaseController {

    @Autowired
    private CeMenuGroupService ceMenuGroupService;

    @GetMapping("/list")
    public TableDataInfo list(
            @RequestParam(required = false) Long shopId,
            @RequestParam(required = false) String name) {
        startPage();
        LambdaQueryWrapper<CeMenuGroup> qw = new LambdaQueryWrapper<>();
        qw.eq(shopId != null, CeMenuGroup::getShopId, shopId);
        qw.like(StringUtils.isNotEmpty(name), CeMenuGroup::getName, name);
        List<CeMenuGroup> list = ceMenuGroupService.list(qw);
        return getDataTable(list);
    }

    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return AjaxResult.success(ceMenuGroupService.getById(id));
    }

    @PostMapping
    public AjaxResult add(@RequestBody CeMenuGroup menuGroup) {
        return toAjax(ceMenuGroupService.addMenuGroup(menuGroup));
    }

    @PutMapping
    public AjaxResult edit(@RequestBody CeMenuGroup menuGroup) {
        return toAjax(ceMenuGroupService.updateMenuGroup(menuGroup));
    }

    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(ceMenuGroupService.removeByIds(Arrays.asList(ids)));
    }
}
