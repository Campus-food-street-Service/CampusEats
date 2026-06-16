package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.community.domain.CeGroupOrder;
import com.campuseats.business.community.domain.CeGroupOrderMember;
import com.campuseats.business.community.service.CeGroupOrderService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/campus/groupOrder")
public class CeGroupOrderController extends BaseController {

    @Autowired
    private CeGroupOrderService groupOrderService;

    @PreAuthorize("@ss.hasPermi('campus:community:list')")
    @GetMapping("/list")
    public TableDataInfo list(CeGroupOrder groupOrder) {
        startPage();
        LambdaQueryWrapper<CeGroupOrder> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.isNotEmpty(groupOrder.getTitle()), CeGroupOrder::getTitle, groupOrder.getTitle());
        qw.like(StringUtils.isNotEmpty(groupOrder.getCreatorName()), CeGroupOrder::getCreatorName, groupOrder.getCreatorName());
        qw.eq(StringUtils.isNotEmpty(groupOrder.getStatus()), CeGroupOrder::getStatus, groupOrder.getStatus());
        qw.orderByDesc(CeGroupOrder::getCreateTime);
        List<CeGroupOrder> list = groupOrderService.list(qw);
        for (CeGroupOrder order : list) {
            groupOrderService.fillShopName(order);
        }
        return getDataTable(list);
    }

    @GetMapping("/{groupOrderId}")
    public AjaxResult getInfo(@PathVariable Long groupOrderId) {
        CeGroupOrder order = groupOrderService.getById(groupOrderId);
        if (order == null) {
            return error("拼单不存在");
        }
        groupOrderService.expireIfNeeded(order);
        groupOrderService.fillShopName(order);
        List<CeGroupOrderMember> members = groupOrderService.getMembers(groupOrderId);

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("members", members);
        return success(result);
    }

    @PreAuthorize("@ss.hasPermi('campus:community:remove')")
    @PutMapping("/close/{groupOrderId}")
    public AjaxResult close(@PathVariable Long groupOrderId) {
        CeGroupOrder order = groupOrderService.getById(groupOrderId);
        if (order == null) {
            return error("拼单不存在");
        }
        groupOrderService.close(groupOrderId);
        return success();
    }

    @PostMapping
    public AjaxResult create(@RequestBody CeGroupOrder groupOrder) {
        if (StringUtils.isEmpty(groupOrder.getTitle())) {
            return error("拼单标题不能为空");
        }
        if (groupOrder.getShopId() == null) {
            return error("请选择店铺");
        }
        if (groupOrder.getDeadlineTime() == null) {
            return error("请设置截止时间");
        }
        Long userId = getUserId();
        String userName = getUsername();
        CeGroupOrder result = groupOrderService.create(groupOrder, userId, userName);
        return success(result);
    }

    @PostMapping("/{groupOrderId}/join")
    public AjaxResult join(@PathVariable Long groupOrderId) {
        Long userId = getUserId();
        String userName = getUsername();
        String errorMsg = groupOrderService.join(groupOrderId, userId, userName);
        if (errorMsg != null) {
            return error(errorMsg);
        }
        return success();
    }

    @GetMapping("/active/list")
    public TableDataInfo listActive(CeGroupOrder groupOrder) {
        startPage();
        LambdaQueryWrapper<CeGroupOrder> qw = new LambdaQueryWrapper<>();
        qw.eq(CeGroupOrder::getStatus, "0");
        qw.like(StringUtils.isNotEmpty(groupOrder.getTitle()), CeGroupOrder::getTitle, groupOrder.getTitle());
        qw.gt(CeGroupOrder::getDeadlineTime, java.time.LocalDateTime.now());
        qw.orderByDesc(CeGroupOrder::getCreateTime);
        List<CeGroupOrder> list = groupOrderService.list(qw);
        for (CeGroupOrder order : list) {
            groupOrderService.fillShopName(order);
        }
        return getDataTable(list);
    }
}
