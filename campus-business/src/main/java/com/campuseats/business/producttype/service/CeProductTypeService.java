package com.campuseats.business.producttype.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.producttype.domain.CeProductType;
import com.campuseats.business.producttype.mapper.CeProductTypeMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CeProductTypeService extends ServiceImpl<CeProductTypeMapper, CeProductType> {

    @Transactional(rollbackFor = Exception.class)
    public boolean addProductType(CeProductType productType) {
        productType.setCreateTime(LocalDateTime.now());
        return save(productType);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean updateProductType(CeProductType productType) {
        productType.setUpdateTime(LocalDateTime.now());
        return updateById(productType);
    }
}
