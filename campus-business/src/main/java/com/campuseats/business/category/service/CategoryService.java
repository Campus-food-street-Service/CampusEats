package com.campuseats.business.category.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.category.domain.CeCategory;
import com.campuseats.business.category.mapper.CeCategoryMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CategoryService extends ServiceImpl<CeCategoryMapper, CeCategory> {

    public Page<CeCategory> pageList(Integer pageNum, Integer pageSize, String name, String status) {
        LambdaQueryWrapper<CeCategory> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CeCategory::getDelFlag, "0");
        if (name != null && !name.isEmpty()) {
            wrapper.like(CeCategory::getName, name);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(CeCategory::getStatus, status);
        }
        wrapper.orderByAsc(CeCategory::getSortOrder, CeCategory::getId);
        return page(new Page<>(pageNum, pageSize), wrapper);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean addCategory(CeCategory category) {
        category.setDelFlag("0");
        category.setCreateTime(LocalDateTime.now());
        return save(category);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategory(CeCategory category) {
        category.setUpdateTime(LocalDateTime.now());
        return updateById(category);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByIds(Long[] ids) {
        for (Long id : ids) {
            CeCategory category = new CeCategory();
            category.setId(id);
            category.setDelFlag("2");
            category.setUpdateTime(LocalDateTime.now());
            updateById(category);
        }
        return true;
    }
}
