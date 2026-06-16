package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.user.domain.CeUser;
import com.campuseats.business.user.mapper.CeUserMapper;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/campus/user")
public class CeUserController extends BaseController {

    @Autowired
    private CeUserMapper ceUserMapper;

    @PreAuthorize("@ss.hasPermi('campus:user:list')")
    @GetMapping("/list")
    public TableDataInfo list(CeUser user) {
        startPage();
        LambdaQueryWrapper<CeUser> qw = new LambdaQueryWrapper<>();
        qw.like(StringUtils.isNotEmpty(user.getUserName()), CeUser::getUserName, user.getUserName());
        qw.like(StringUtils.isNotEmpty(user.getPhone()), CeUser::getPhone, user.getPhone());
        qw.eq(StringUtils.isNotEmpty(user.getStatus()), CeUser::getStatus, user.getStatus());
        qw.orderByDesc(CeUser::getCreateTime);
        List<CeUser> list = ceUserMapper.selectList(qw);
        return getDataTable(list);
    }

    @PreAuthorize("@ss.hasPermi('campus:user:query')")
    @GetMapping("/{id}")
    public AjaxResult getInfo(@PathVariable Long id) {
        return success(ceUserMapper.selectById(id));
    }

    @PreAuthorize("@ss.hasPermi('campus:user:edit')")
    @PutMapping
    public AjaxResult edit(@RequestBody CeUser user) {
        return toAjax(ceUserMapper.updateById(user));
    }
}
