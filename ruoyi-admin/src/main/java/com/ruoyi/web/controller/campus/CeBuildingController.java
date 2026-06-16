package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.location.domain.CeBuilding;
import com.campuseats.business.location.domain.CeCampus;
import com.campuseats.business.location.service.CeBuildingService;
import com.campuseats.business.location.service.CeCampusService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/campus/building")
public class CeBuildingController extends BaseController {

    @Autowired
    private CeBuildingService ceBuildingService;

    @Autowired
    private CeCampusService ceCampusService;

    @PreAuthorize("@ss.hasPermi('campus:building:list')")
    @GetMapping("/list")
    public TableDataInfo list(CeBuilding building) {
        startPage();
        LambdaQueryWrapper<CeBuilding> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.isNotEmpty(building.getBuildingName()), CeBuilding::getBuildingName, building.getBuildingName());
        qw.eq(building.getCampusId() != null, CeBuilding::getCampusId, building.getCampusId());
        qw.eq(StringUtils.isNotEmpty(building.getBuildingType()), CeBuilding::getBuildingType, building.getBuildingType());
        qw.orderByDesc(CeBuilding::getCreateTime);
        List<CeBuilding> list = ceBuildingService.list(qw);
        Set<Long> campusIds = list.stream().map(CeBuilding::getCampusId).collect(Collectors.toSet());
        if (!campusIds.isEmpty()) {
            Map<Long, String> campusMap = ceCampusService.listByIds(campusIds).stream()
                    .collect(Collectors.toMap(CeCampus::getCampusId, CeCampus::getCampusName));
            list.forEach(b -> b.setCampusName(campusMap.get(b.getCampusId())));
        }
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('campus:building:query')")
    @GetMapping("/{buildingId}")
    public AjaxResult getInfo(@PathVariable Long buildingId) {
        return success(ceBuildingService.getById(buildingId));
    }

    @PreAuthorize("@ss.hasPermi('campus:building:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CeBuilding building) {
        return toAjax(ceBuildingService.save(building));
    }

    @PreAuthorize("@ss.hasPermi('campus:building:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CeBuilding building) {
        return toAjax(ceBuildingService.updateById(building));
    }

    @PreAuthorize("@ss.hasPermi('campus:building:remove')")
    @DeleteMapping("/{buildingIds}")
    public AjaxResult remove(@PathVariable Long[] buildingIds) {
        return toAjax(ceBuildingService.removeByIds(List.of(buildingIds)));
    }
}
