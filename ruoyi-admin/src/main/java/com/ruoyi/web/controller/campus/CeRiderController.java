package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.rider.domain.CeRider;
import com.campuseats.business.rider.service.CeRiderService;
import com.campuseats.business.delivery.service.RiderService;
import com.campuseats.business.user.domain.CeUser;
import com.campuseats.business.user.mapper.CeUserMapper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/campus/rider")
public class CeRiderController extends BaseController {

    @Autowired
    private CeRiderService ceRiderService;

    @Autowired
    private CeUserMapper ceUserMapper;

    @Autowired
    private RiderService riderService;

    @PreAuthorize("@ss.hasPermi('campus:rider:list')")
    @GetMapping("/list")
    public TableDataInfo list(CeRider rider) {
        startPage();
        LambdaQueryWrapper<CeRider> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.isNotEmpty(rider.getRealName()), CeRider::getRealName, rider.getRealName());
        qw.like(StringUtils.isNotEmpty(rider.getPhone()), CeRider::getPhone, rider.getPhone());
        qw.eq(StringUtils.isNotEmpty(rider.getStatus()), CeRider::getStatus, rider.getStatus());
        qw.orderByDesc(CeRider::getCreateTime);
        List<CeRider> list = ceRiderService.list(qw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('campus:rider:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(ceRiderService.getById(id));
    }

    @PreAuthorize("@ss.hasPermi('campus:rider:add')")
    @PostMapping
    public AjaxResult add(@RequestBody CeRider rider) {
        Long existingCount = ceUserMapper.selectCount(
                new LambdaQueryWrapper<CeUser>().eq(CeUser::getPhone, rider.getPhone()));
        if (existingCount > 0) {
            return error("该手机号已注册");
        }

        CeUser user = new CeUser();
        user.setUserName(rider.getPhone());
        user.setNickName(rider.getRealName());
        user.setPhone(rider.getPhone());
        user.setPassword(SecurityUtils.encryptPassword("123456"));
        user.setRole("rider");
        user.setStatus("0");
        ceUserMapper.insert(user);

        rider.setUserId(user.getId());
        ceRiderService.save(rider);

        // 同步创建 ce_delivery_rider（运行时配送表）
        com.campuseats.business.delivery.domain.CeDeliveryRider deliveryRider = new com.campuseats.business.delivery.domain.CeDeliveryRider();
        deliveryRider.setRiderName(rider.getRealName());
        deliveryRider.setPhone(rider.getPhone());
        deliveryRider.setStatus("ONLINE");
        deliveryRider.setCurrentLoad(0);
        deliveryRider.setMaxLoad(5);
        riderService.save(deliveryRider);

        return success();
    }

    @PreAuthorize("@ss.hasPermi('campus:rider:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CeRider rider) {
        return toAjax(ceRiderService.updateById(rider));
    }

    @PreAuthorize("@ss.hasPermi('campus:rider:remove')")
    @DeleteMapping("/{ids}")
    public AjaxResult remove(@PathVariable Long[] ids) {
        return toAjax(ceRiderService.removeByIds(List.of(ids)));
    }

    @PreAuthorize("@ss.hasPermi('campus:rider:edit')")
    @PutMapping("/changeStatus")
    public AjaxResult changeStatus(@RequestBody CeRider rider) {
        CeRider update = new CeRider();
        update.setId(rider.getId());
        update.setStatus(rider.getStatus());
        return toAjax(ceRiderService.updateById(update));
    }
}
