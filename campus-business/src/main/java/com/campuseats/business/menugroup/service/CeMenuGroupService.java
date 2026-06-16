package com.campuseats.business.menugroup.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.menugroup.domain.CeMenuGroup;
import com.campuseats.business.menugroup.mapper.CeMenuGroupMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CeMenuGroupService extends ServiceImpl<CeMenuGroupMapper, CeMenuGroup> {

    public List<CeMenuGroup> listByShopId(Long shopId) {
        return list(new LambdaQueryWrapper<CeMenuGroup>()
                .eq(CeMenuGroup::getShopId, shopId)
                .orderByAsc(CeMenuGroup::getSort));
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean addMenuGroup(CeMenuGroup menuGroup) {
        menuGroup.setCreateTime(LocalDateTime.now());
        return save(menuGroup);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean updateMenuGroup(CeMenuGroup menuGroup) {
        menuGroup.setUpdateTime(LocalDateTime.now());
        return updateById(menuGroup);
    }
}
