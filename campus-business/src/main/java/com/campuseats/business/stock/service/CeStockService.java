package com.campuseats.business.stock.service;

import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.shop.domain.CeSku;
import com.campuseats.business.shop.service.CeSkuService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;

/**
 * 库存管理 Service (Redis-based stock)
 * <p>Migrated from JPA StockService to MyBatis-Plus style.</p>
 */
@Slf4j
@Service
public class CeStockService {

    private static final String STOCK_KEY_PREFIX = "ce:stock:";

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private RedisScript<Long> deductStockScript;

    @Autowired
    private RedisScript<Long> restoreStockScript;

    @Autowired
    private CeSkuService skuService;

    private String stockKey(Long skuId) {
        return STOCK_KEY_PREFIX + skuId;
    }

    /**
     * 从数据库加载SKU库存到Redis
     */
    public void initStock(Long skuId) {
        CeSku sku = skuService.getById(skuId);
        if (sku == null) {
            throw new BusinessException("SKU不存在: " + skuId);
        }
        String key = stockKey(skuId);
        redisTemplate.opsForValue().set(key, String.valueOf(sku.getStock()));
        log.debug("初始化库存: {} -> {}", key, sku.getStock());
    }

    /**
     * 加载所有启用状态的SKU库存到Redis
     */
    public void initAllStocks() {
        List<CeSku> allSkus = skuService.list();
        int count = 0;
        for (CeSku sku : allSkus) {
            if (sku.getStatus() != null && sku.getStatus() == 1) {
                String key = stockKey(sku.getId());
                redisTemplate.opsForValue().set(key, String.valueOf(sku.getStock()));
                count++;
            }
        }
        log.info("初始化库存完成，共加载 {} 个SKU", count);
    }

    /**
     * 原子扣减库存
     */
    public boolean deductStock(Long skuId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("扣减数量必须大于0");
        }
        String key = stockKey(skuId);
        Long result = redisTemplate.execute(
                deductStockScript,
                Collections.singletonList(key),
                String.valueOf(quantity)
        );
        if (result == null) {
            throw new BusinessException("库存Redis脚本执行异常");
        }
        if (result == -1L) {
            initStock(skuId);
            return false;
        }
        if (result == 0L) {
            log.warn("库存不足: skuId={}, 扣减数量={}", skuId, quantity);
            return false;
        }
        log.debug("库存扣减成功: skuId={}, 扣减数量={}", skuId, quantity);
        return true;
    }

    /**
     * 原子恢复库存（订单取消/退款时调用）
     */
    public void restoreStock(Long skuId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new BusinessException("恢复数量必须大于0");
        }
        String key = stockKey(skuId);
        Long result = redisTemplate.execute(
                restoreStockScript,
                Collections.singletonList(key),
                String.valueOf(quantity)
        );
        if (result == null || result == -1L) {
            initStock(skuId);
            if (quantity > 0) {
                redisTemplate.execute(restoreStockScript, Collections.singletonList(key), String.valueOf(quantity));
            }
        }
        log.debug("库存恢复成功: skuId={}, 恢复数量={}", skuId, quantity);
    }

    /**
     * 批量恢复库存
     */
    public void restoreStockBatch(List<Long> skuIds, List<Integer> quantities) {
        for (int i = 0; i < skuIds.size(); i++) {
            restoreStock(skuIds.get(i), quantities.get(i));
        }
    }

    /**
     * 查询Redis中的当前库存
     */
    public Integer getStock(Long skuId) {
        String key = stockKey(skuId);
        String value = redisTemplate.opsForValue().get(key);
        if (value == null) {
            initStock(skuId);
            value = redisTemplate.opsForValue().get(key);
        }
        if (value != null) {
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException e) {
                return 0;
            }
        }
        return 0;
    }

    /**
     * 手动同步库存到Redis
     */
    public void syncStockToRedis(Long skuId, Integer stock) {
        String key = stockKey(skuId);
        redisTemplate.opsForValue().set(key, String.valueOf(stock));
    }

    /**
     * 将Redis库存同步到数据库（供定时任务调用）
     */
    public int syncStockToDb() {
        List<CeSku> allSkus = skuService.list();
        int synced = 0;
        for (CeSku sku : allSkus) {
            if (sku.getStatus() == null || sku.getStatus() != 1) {
                continue;
            }
            String key = stockKey(sku.getId());
            String value = redisTemplate.opsForValue().get(key);
            if (value == null) {
                continue;
            }
            int redisStock;
            try {
                redisStock = Integer.parseInt(value);
            } catch (NumberFormatException e) {
                continue;
            }
            if (sku.getStock() == null || redisStock != sku.getStock()) {
                sku.setStock(redisStock);
                skuService.updateById(sku);
                synced++;
            }
        }
        if (synced > 0) {
            log.info("库存同步完成，共同步 {} 个SKU", synced);
        }
        return synced;
    }
}
