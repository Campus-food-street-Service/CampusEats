package com.campuseats.business.favorite.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.favorite.domain.CeFavorite;
import com.campuseats.business.favorite.mapper.CeFavoriteMapper;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.mapper.CeShopMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户收藏 Service
 */
@Service
public class CeFavoriteService extends ServiceImpl<CeFavoriteMapper, CeFavorite> {

    @Autowired
    private CeShopMapper shopMapper;

    /**
     * 收藏店铺
     */
    @Transactional
    public CeFavorite addFavorite(Long userId, Long shopId) {
        CeShop shop = shopMapper.selectById(shopId);
        if (shop == null) {
            throw new BusinessException("店铺不存在");
        }

        CeFavorite existing = getOne(new LambdaQueryWrapper<CeFavorite>()
                .eq(CeFavorite::getUserId, userId)
                .eq(CeFavorite::getShopId, shopId));
        if (existing != null) {
            throw new BusinessException("已收藏该店铺");
        }

        CeFavorite favorite = new CeFavorite();
        favorite.setUserId(userId);
        favorite.setShopId(shopId);
        favorite.setCreateTime(LocalDateTime.now());
        save(favorite);
        return favorite;
    }

    /**
     * 取消收藏
     */
    @Transactional
    public void removeFavorite(Long userId, Long shopId) {
        boolean removed = remove(new LambdaQueryWrapper<CeFavorite>()
                .eq(CeFavorite::getUserId, userId)
                .eq(CeFavorite::getShopId, shopId));
        if (!removed) {
            throw new BusinessException("未收藏该店铺");
        }
    }

    /**
     * 查询用户收藏列表
     */
    @Transactional(readOnly = true)
    public List<CeFavorite> listFavorites(Long userId) {
        return list(new LambdaQueryWrapper<CeFavorite>()
                .eq(CeFavorite::getUserId, userId)
                .orderByDesc(CeFavorite::getCreateTime));
    }

    /**
     * 检查是否已收藏
     */
    @Transactional(readOnly = true)
    public boolean isFavorited(Long userId, Long shopId) {
        return count(new LambdaQueryWrapper<CeFavorite>()
                .eq(CeFavorite::getUserId, userId)
                .eq(CeFavorite::getShopId, shopId)) > 0;
    }
}
