package com.campuseats.business.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.common.dto.CategoryRequest;
import com.campuseats.business.common.dto.CategoryResponse;
import com.campuseats.business.common.dto.CategorySortRequest;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.shop.domain.CeProduct;
import com.campuseats.business.shop.domain.CeProductCategory;
import com.campuseats.business.shop.mapper.CeProductCategoryMapper;
import com.campuseats.business.shop.mapper.CeProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 商品分类 Service
 * <p>Migrated from JPA CategoryService to MyBatis-Plus style.</p>
 */
@Service
public class CeProductCategoryService extends ServiceImpl<CeProductCategoryMapper, CeProductCategory> {

    @Autowired
    private CeProductMapper productMapper;

    @Autowired
    private CeShopService shopService;

    @Transactional
    public CategoryResponse createCategory(Long merchantId, Long shopId, CategoryRequest request) {
        shopService.findShopOwnedBy(shopId, merchantId);

        long duplicateCount = count(new LambdaQueryWrapper<CeProductCategory>()
                .eq(CeProductCategory::getName, request.getName())
                .eq(CeProductCategory::getShopId, shopId));
        if (duplicateCount > 0) {
            throw new BusinessException("该店铺已存在同名分类");
        }

        List<CeProductCategory> existing = list(new LambdaQueryWrapper<CeProductCategory>()
                .eq(CeProductCategory::getShopId, shopId)
                .orderByAsc(CeProductCategory::getSort));
        int maxSort = existing.stream()
                .mapToInt(c -> c.getSort() != null ? c.getSort() : 0)
                .max()
                .orElse(-1);

        CeProductCategory category = new CeProductCategory();
        category.setShopId(shopId);
        category.setName(request.getName());
        category.setSort(maxSort + 1);
        save(category);

        return toResponse(category);
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> listCategories(Long merchantId, Long shopId) {
        shopService.findShopOwnedBy(shopId, merchantId);
        return list(new LambdaQueryWrapper<CeProductCategory>()
                .eq(CeProductCategory::getShopId, shopId)
                .orderByAsc(CeProductCategory::getSort))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public CategoryResponse getCategory(Long merchantId, Long shopId, Long categoryId) {
        shopService.findShopOwnedBy(shopId, merchantId);
        return toResponse(findCategoryInShop(categoryId, shopId));
    }

    @Transactional
    public CategoryResponse updateCategory(Long merchantId, Long shopId, Long categoryId, CategoryRequest request) {
        shopService.findShopOwnedBy(shopId, merchantId);
        CeProductCategory category = findCategoryInShop(categoryId, shopId);

        if (!category.getName().equals(request.getName())) {
            long dup = count(new LambdaQueryWrapper<CeProductCategory>()
                    .eq(CeProductCategory::getName, request.getName())
                    .eq(CeProductCategory::getShopId, shopId));
            if (dup > 0) {
                throw new BusinessException("该店铺已存在同名分类");
            }
        }

        category.setName(request.getName());
        updateById(category);
        return toResponse(category);
    }

    @Transactional
    public void deleteCategory(Long merchantId, Long shopId, Long categoryId) {
        shopService.findShopOwnedBy(shopId, merchantId);
        findCategoryInShop(categoryId, shopId);

        long onSaleCount = productMapper.selectCount(new LambdaQueryWrapper<CeProduct>()
                .eq(CeProduct::getMenuGroupId, categoryId)
                .eq(CeProduct::getStatus, 1));
        if (onSaleCount > 0) {
            throw new BusinessException("该分类下存在在售商品，无法删除");
        }

        removeById(categoryId);
    }

    @Transactional
    public List<CategoryResponse> sortCategories(Long merchantId, Long shopId, CategorySortRequest request) {
        shopService.findShopOwnedBy(shopId, merchantId);

        List<CeProductCategory> existingCategories = list(new LambdaQueryWrapper<CeProductCategory>()
                .eq(CeProductCategory::getShopId, shopId)
                .orderByAsc(CeProductCategory::getSort));
        Map<Long, CeProductCategory> categoryMap = existingCategories.stream()
                .collect(Collectors.toMap(CeProductCategory::getId, Function.identity()));

        for (CategorySortRequest.SortItem item : request.getItems()) {
            CeProductCategory cat = categoryMap.get(item.getId());
            if (cat == null || !cat.getShopId().equals(shopId)) {
                throw new BusinessException("分类ID " + item.getId() + " 不属于该店铺");
            }
            cat.setSort(item.getSortOrder());
            updateById(cat);
        }

        return list(new LambdaQueryWrapper<CeProductCategory>()
                .eq(CeProductCategory::getShopId, shopId)
                .orderByAsc(CeProductCategory::getSort))
                .stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public CeProductCategory findCategoryInShop(Long categoryId, Long shopId) {
        CeProductCategory category = getOne(new LambdaQueryWrapper<CeProductCategory>()
                .eq(CeProductCategory::getId, categoryId)
                .eq(CeProductCategory::getShopId, shopId));
        if (category == null) {
            throw new BusinessException("分类不存在");
        }
        return category;
    }

    private CategoryResponse toResponse(CeProductCategory category) {
        return CategoryResponse.builder()
                .id(category.getId())
                .shopId(category.getShopId())
                .name(category.getName())
                .sortOrder(category.getSort())
                .createTime(category.getCreateTime())
                .updateTime(category.getUpdateTime())
                .build();
    }
}
