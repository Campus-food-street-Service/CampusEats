package com.ruoyi.web.controller.student;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.common.dto.GroupOrderSubmitRequest;
import com.campuseats.business.community.domain.CeGroupOrder;
import com.campuseats.business.community.service.CeGroupOrderService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/groupOrder")
public class GroupOrderController extends BaseController {

    @Autowired
    private CeGroupOrderService groupOrderService;

    @GetMapping("/active/list")
    public TableDataInfo activeList(CeGroupOrder query) {
        startPage();
        LambdaQueryWrapper<CeGroupOrder> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CeGroupOrder::getStatus, "0");
        wrapper.gt(CeGroupOrder::getDeadlineTime, LocalDateTime.now());
        wrapper.like(StringUtils.isNotEmpty(query.getTitle()), CeGroupOrder::getTitle, query.getTitle());
        wrapper.eq(query.getShopId() != null, CeGroupOrder::getShopId, query.getShopId());
        wrapper.orderByDesc(CeGroupOrder::getCreateTime);
        List<CeGroupOrder> list = groupOrderService.list(wrapper);
        Long userId = SecurityUtils.getUserId();
        for (CeGroupOrder order : list) {
            groupOrderService.fillShopName(order);
            order.setCurrentUserId(userId);
            order.setMembers(groupOrderService.getMembers(order.getGroupOrderId()));
        }
        return getDataTable(list);
    }

    @GetMapping("/{groupOrderId}")
    public AjaxResult detail(@PathVariable Long groupOrderId) {
        CeGroupOrder order = groupOrderService.getDetail(groupOrderId, SecurityUtils.getUserId());
        if (order == null) {
            return error("拼单不存在");
        }
        return success(order);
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
        return success(groupOrderService.create(groupOrder, SecurityUtils.getUserId(), SecurityUtils.getUsername()));
    }

    @PostMapping("/{groupOrderId}/join")
    public AjaxResult join(@PathVariable Long groupOrderId) {
        String errorMsg = groupOrderService.join(groupOrderId, SecurityUtils.getUserId(), SecurityUtils.getUsername());
        return errorMsg == null ? success() : error(errorMsg);
    }

    @PostMapping("/{groupOrderId}/items")
    public AjaxResult submitItems(@PathVariable Long groupOrderId, @RequestBody GroupOrderSubmitRequest request) {
        groupOrderService.submitItems(groupOrderId, SecurityUtils.getUserId(), SecurityUtils.getUsername(), request.getItems());
        return success(groupOrderService.getDetail(groupOrderId, SecurityUtils.getUserId()));
    }
}
