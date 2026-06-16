package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.location.domain.CeCampus;
import com.campuseats.business.location.service.CeCampusService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/campus/campus")
public class CeCampusController extends BaseController {

    @Autowired
    private CeCampusService ceCampusService;

    @PreAuthorize("@ss.hasPermi('campus:campus:list')")
    @GetMapping("/list")
    public TableDataInfo list(CeCampus campus) {
        startPage();
        LambdaQueryWrapper<CeCampus> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.isNotEmpty(campus.getCampusName()), CeCampus::getCampusName, campus.getCampusName());
        qw.eq(StringUtils.isNotEmpty(campus.getStatus()), CeCampus::getStatus, campus.getStatus());
        qw.orderByDesc(CeCampus::getCreateTime);
        List<CeCampus> list = ceCampusService.list(qw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('campus:campus:query')")
    @GetMapping("/{campusId}")
    public AjaxResult getInfo(@PathVariable Long campusId) {
        return success(ceCampusService.getById(campusId));
    }

    @PreAuthorize("@ss.hasPermi('campus:campus:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CeCampus campus) {
        return toAjax(ceCampusService.save(campus));
    }

    @PreAuthorize("@ss.hasPermi('campus:campus:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CeCampus campus) {
        return toAjax(ceCampusService.updateById(campus));
    }

    @PreAuthorize("@ss.hasPermi('campus:campus:remove')")
    @DeleteMapping("/{campusIds}")
    public AjaxResult remove(@PathVariable Long[] campusIds) {
        return toAjax(ceCampusService.removeByIds(List.of(campusIds)));
    }
}
