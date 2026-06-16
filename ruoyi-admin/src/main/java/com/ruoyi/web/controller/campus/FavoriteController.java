package com.ruoyi.web.controller.campus;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.favorite.domain.CeFavorite;
import com.campuseats.business.favorite.service.CeFavoriteService;
import com.ruoyi.common.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {

    private final CeFavoriteService ceFavoriteService;

    @PostMapping("/toggle/{shopId}")
    public ResponseEntity<Map<String, Object>> toggle(@PathVariable Long shopId) {
        Long userId = SecurityUtils.getUserId();
        boolean exists = ceFavoriteService.count(new LambdaQueryWrapper<CeFavorite>()
                .eq(CeFavorite::getUserId, userId)
                .eq(CeFavorite::getShopId, shopId)) > 0;
        Map<String, Object> result = new HashMap<>();
        if (exists) {
            ceFavoriteService.remove(new LambdaQueryWrapper<CeFavorite>()
                    .eq(CeFavorite::getUserId, userId)
                    .eq(CeFavorite::getShopId, shopId));
            result.put("favorited", false);
        } else {
            CeFavorite favorite = new CeFavorite();
            favorite.setUserId(userId);
            favorite.setShopId(shopId);
            ceFavoriteService.save(favorite);
            result.put("favorited", true);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping
    public ResponseEntity<List<CeFavorite>> list() {
        Long userId = SecurityUtils.getUserId();
        List<CeFavorite> favorites = ceFavoriteService.list(new LambdaQueryWrapper<CeFavorite>()
                .eq(CeFavorite::getUserId, userId)
                .orderByDesc(CeFavorite::getCreateTime));
        return ResponseEntity.ok(favorites);
    }

    @GetMapping("/check/{shopId}")
    public ResponseEntity<Map<String, Object>> check(@PathVariable Long shopId) {
        Long userId = SecurityUtils.getUserId();
        boolean favorited = ceFavoriteService.count(new LambdaQueryWrapper<CeFavorite>()
                .eq(CeFavorite::getUserId, userId)
                .eq(CeFavorite::getShopId, shopId)) > 0;
        Map<String, Object> result = new HashMap<>();
        result.put("favorited", favorited);
        return ResponseEntity.ok(result);
    }
}
