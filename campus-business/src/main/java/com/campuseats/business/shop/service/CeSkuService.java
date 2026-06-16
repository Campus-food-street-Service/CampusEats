package com.campuseats.business.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.common.dto.*;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.shop.domain.CeProduct;
import com.campuseats.business.shop.domain.CeSku;
import com.campuseats.business.shop.domain.CeSpec;
import com.campuseats.business.shop.mapper.CeSkuMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * SKU Service
 * <p>Migrated from JPA SkuService to MyBatis-Plus style.</p>
 */
@Service
public class CeSkuService extends ServiceImpl<CeSkuMapper, CeSku> {

    @Autowired
    @Lazy
    private CeSpecService specService;

    @Autowired
    @Lazy
    private CeProductService productService;

    @Autowired
    private CeShopService shopService;

    @Transactional
    public List<SpecGroupResponse> saveSpecs(Long merchantId, Long shopId, Long productId,
                                              List<SpecGroupRequest> specGroupRequests) {
        shopService.findShopOwnedBy(shopId, merchantId);
        productService.findProductInShop(productId, shopId);
        CeProduct product = productService.getById(productId);
        if (product == null) {
            throw new BusinessException("商品不存在");
        }

        // Preserve existing SKU prices/stock by specCombination
        Map<String, CeSku> existingSkuMap = list(new LambdaQueryWrapper<CeSku>()
                .eq(CeSku::getProductId, productId))
                .stream()
                .filter(sku -> sku.getSpecValues() != null)
                .collect(Collectors.toMap(CeSku::getSpecValues, Function.identity(), (a, b) -> a));

        // Delete existing SKUs and specs
        remove(new LambdaQueryWrapper<CeSku>().eq(CeSku::getProductId, productId));
        specService.remove(new LambdaQueryWrapper<CeSpec>().eq(CeSpec::getProductId, productId));

        if (specGroupRequests == null || specGroupRequests.isEmpty()) {
            CeSku defaultSku = new CeSku();
            defaultSku.setProductId(productId);
            defaultSku.setSpecValues("{}");
            defaultSku.setPrice(product.getPrice());
            defaultSku.setStock(0);
            defaultSku.setStatus(1);
            save(defaultSku);
            return List.of();
        }

        List<CeSpec> savedSpecs = new ArrayList<>();
        List<List<String>> valueLists = new ArrayList<>();
        List<String> groupNames = new ArrayList<>();

        for (int i = 0; i < specGroupRequests.size(); i++) {
            SpecGroupRequest req = specGroupRequests.get(i);
            CeSpec spec = new CeSpec();
            spec.setProductId(productId);
            spec.setName(req.getName());
            spec.setSort(i);
            specService.save(spec);
            savedSpecs.add(spec);
            groupNames.add(req.getName());
            valueLists.add(req.getValues());
        }

        // Generate combinations and create SKUs
        List<Map<String, String>> combinations = generateCombinations(groupNames, valueLists);

        int sortOrder = 0;
        for (Map<String, String> combo : combinations) {
            String specJson = toJson(combo);
            String name = String.join("+", combo.values());

            CeSku sku = new CeSku();
            sku.setProductId(productId);
            sku.setSpecValues(specJson);
            sku.setPrice(product.getPrice());
            sku.setStock(0);
            sku.setStatus(1);

            // Restore existing price/stock if matching spec combination
            CeSku existing = existingSkuMap.get(specJson);
            if (existing != null) {
                sku.setPrice(existing.getPrice());
                sku.setStock(existing.getStock());
            }

            save(sku);
        }

        return savedSpecs.stream().map(spec ->
                SpecGroupResponse.builder()
                        .id(spec.getId())
                        .name(spec.getName())
                        .sortOrder(spec.getSort())
                        .values(List.of()) // spec values are embedded in the combination JSON
                        .build()
        ).collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<SpecGroupResponse> getSpecs(Long merchantId, Long shopId, Long productId) {
        shopService.findShopOwnedBy(shopId, merchantId);
        productService.findProductInShop(productId, shopId);

        List<CeSpec> specs = specService.list(new LambdaQueryWrapper<CeSpec>()
                .eq(CeSpec::getProductId, productId)
                .orderByAsc(CeSpec::getSort));

        return specs.stream().map(spec ->
                SpecGroupResponse.builder()
                        .id(spec.getId())
                        .name(spec.getName())
                        .sortOrder(spec.getSort())
                        .values(List.of())
                        .build()
        ).collect(Collectors.toList());
    }

    @Transactional
    public List<ProductResponse.SkuResponse> updateSkus(Long merchantId, Long shopId, Long productId,
                                                         List<SkuUpdateRequest> requests) {
        shopService.findShopOwnedBy(shopId, merchantId);
        productService.findProductInShop(productId, shopId);

        Map<Long, CeSku> skuMap = list(new LambdaQueryWrapper<CeSku>()
                .eq(CeSku::getProductId, productId))
                .stream()
                .collect(Collectors.toMap(CeSku::getId, Function.identity()));

        for (SkuUpdateRequest req : requests) {
            CeSku sku = skuMap.get(req.getId());
            if (sku == null) {
                throw new BusinessException("SKU ID " + req.getId() + " 不属于该商品");
            }
            if (req.getPrice() != null) {
                sku.setPrice(req.getPrice());
            }
            if (req.getStock() != null) {
                sku.setStock(req.getStock());
            }
            updateById(sku);
        }

        return list(new LambdaQueryWrapper<CeSku>()
                .eq(CeSku::getProductId, productId)
                .orderByAsc(CeSku::getId))
                .stream()
                .map(this::toSkuResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ProductResponse.SkuResponse> listSkus(Long merchantId, Long shopId, Long productId) {
        shopService.findShopOwnedBy(shopId, merchantId);
        productService.findProductInShop(productId, shopId);

        return list(new LambdaQueryWrapper<CeSku>()
                .eq(CeSku::getProductId, productId)
                .orderByAsc(CeSku::getId))
                .stream()
                .map(this::toSkuResponse)
                .collect(Collectors.toList());
    }

    // ==================== Internal Helpers ====================

    private List<Map<String, String>> generateCombinations(List<String> groupNames,
                                                            List<List<String>> valueLists) {
        List<Map<String, String>> result = new ArrayList<>();
        result.add(new LinkedHashMap<>());

        for (int i = 0; i < groupNames.size(); i++) {
            String groupName = groupNames.get(i);
            List<String> values = valueLists.get(i);
            List<Map<String, String>> newResult = new ArrayList<>();

            for (Map<String, String> existing : result) {
                for (String value : values) {
                    Map<String, String> newCombo = new LinkedHashMap<>(existing);
                    newCombo.put(groupName, value);
                    newResult.add(newCombo);
                }
            }
            result = newResult;
        }
        return result;
    }

    private String toJson(Map<String, String> combo) {
        TreeMap<String, String> sorted = new TreeMap<>(combo);
        StringBuilder sb = new StringBuilder("{");
        int i = 0;
        for (Map.Entry<String, String> e : sorted.entrySet()) {
            if (i > 0) sb.append(",");
            sb.append("\"").append(escapeJson(e.getKey())).append("\":\"")
                    .append(escapeJson(e.getValue())).append("\"");
            i++;
        }
        sb.append("}");
        return sb.toString();
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private ProductResponse.SkuResponse toSkuResponse(CeSku sku) {
        return ProductResponse.SkuResponse.builder()
                .id(sku.getId())
                .name(sku.getSpecValues())
                .price(sku.getPrice())
                .stock(sku.getStock())
                .status(sku.getStatus() != null ? String.valueOf(sku.getStatus()) : null)
                .specCombination(sku.getSpecValues())
                .createTime(sku.getCreateTime())
                .updateTime(sku.getUpdateTime())
                .build();
    }
}
