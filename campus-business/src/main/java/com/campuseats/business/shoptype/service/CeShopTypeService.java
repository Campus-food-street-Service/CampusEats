package com.campuseats.business.shoptype.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.shoptype.domain.CeShopType;
import com.campuseats.business.shoptype.mapper.CeShopTypeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CeShopTypeService extends ServiceImpl<CeShopTypeMapper, CeShopType> {

    @Transactional(rollbackFor = Exception.class)
    public boolean addShopType(CeShopType shopType) {
        shopType.setDelFlag("0");
        shopType.setCreateTime(LocalDateTime.now());
        return save(shopType);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean updateShopType(CeShopType shopType) {
        shopType.setUpdateTime(LocalDateTime.now());
        return updateById(shopType);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByIds(Long[] ids) {
        for (Long id : ids) {
            CeShopType shopType = new CeShopType();
            shopType.setId(id);
            shopType.setDelFlag("2");
            shopType.setUpdateTime(LocalDateTime.now());
            updateById(shopType);
        }
        return true;
    }
}
