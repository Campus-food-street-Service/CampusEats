package com.ruoyi.web.controller.merchant;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campuseats.business.common.dto.*;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.shop.domain.CeProduct;
import com.campuseats.business.shop.domain.CeProductCategory;
import com.campuseats.business.shop.domain.CeSku;
import com.campuseats.business.shop.domain.CeSpec;
import com.campuseats.business.shop.service.CeProductCategoryService;
import com.campuseats.business.shop.service.CeProductService;
import com.campuseats.business.shop.service.CeShopService;
import com.campuseats.business.shop.service.CeSkuService;
import com.campuseats.business.shop.service.CeSpecService;
import com.ruoyi.common.core.controller.BaseController;
import com.ruoyi.common.core.domain.AjaxResult;
import com.ruoyi.common.core.page.TableDataInfo;
import com.ruoyi.common.utils.SecurityUtils;
import com.ruoyi.common.utils.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/merchant/product")
public class MerchantProductController extends BaseController {

    @Autowired
    private CeProductService productService;

    @Autowired
    private CeProductCategoryService categoryService;

    @Autowired
    private CeShopService shopService;

    @Autowired
    private CeSkuService skuService;

    @Autowired
    private CeSpecService specService;

    private Long getCurrentShopId() {
        Long merchantId = SecurityUtils.getUserId();
        List<ShopResponse> shops = shopService.listMyShops(merchantId);
        if (shops == null || shops.isEmpty()) {
            throw new BusinessException("当前用户没有关联店铺");
        }
        return shops.get(0).getId();
    }

    private Long getCurrentMerchantId() {
        return SecurityUtils.getUserId();
    }

    @GetMapping("/category/list")
    public AjaxResult categoryList() {
        Long merchantId = getCurrentMerchantId();
        Long shopId = getCurrentShopId();
        List<CategoryResponse> categories = categoryService.listCategories(merchantId, shopId);
        return success(categories);
    }

    @PostMapping("/category")
    public AjaxResult addCategory(@RequestBody CategoryRequest request) {
        Long merchantId = getCurrentMerchantId();
        Long shopId = getCurrentShopId();
        CategoryResponse response = categoryService.createCategory(merchantId, shopId, request);
        return success(response);
    }

    @PutMapping("/category")
    public AjaxResult updateCategory(@RequestBody Map<String, Object> params) {
        Long merchantId = getCurrentMerchantId();
        Long shopId = getCurrentShopId();
        Long categoryId = Long.valueOf(params.get("id").toString());
        CeProductCategory category = new CeProductCategory();
        category.setId(categoryId);
        if (params.get("name") != null) {
            category.setName(params.get("name").toString());
        }
        if (params.get("sort") != null) {
            category.setSort(Integer.valueOf(params.get("sort").toString()));
        }
        categoryService.updateById(category);
        return success();
    }

    @DeleteMapping("/category/{id}")
    public AjaxResult deleteCategory(@PathVariable Long id) {
        Long merchantId = getCurrentMerchantId();
        Long shopId = getCurrentShopId();
        categoryService.deleteCategory(merchantId, shopId, id);
        return success();
    }

    @GetMapping("/list")
    public TableDataInfo productList(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long merchantId = getCurrentMerchantId();
        Long shopId = getCurrentShopId();

        startPage();
        LambdaQueryWrapper<CeProduct> qw = new LambdaQueryWrapper<>();
        qw.eq(CeProduct::getShopId, shopId);
        if (StringUtils.isNotEmpty(name)) {
            qw.like(CeProduct::getName, name);
        }
        if (StringUtils.isNotEmpty(status)) {
            qw.eq(CeProduct::getStatus, Integer.valueOf(status));
        }
        if (categoryId != null) {
            qw.eq(CeProduct::getMenuGroupId, categoryId);
        }
        qw.orderByAsc(CeProduct::getSort).orderByDesc(CeProduct::getCreateTime);
        List<CeProduct> list = productService.list(qw);

        Set<Long> catIds = list.stream()
                .map(CeProduct::getMenuGroupId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> catNameMap = new HashMap<>();
        if (!catIds.isEmpty()) {
            categoryService.listByIds(catIds).forEach(
                    c -> catNameMap.put(c.getId(), c.getName()));
        }

        List<Long> productIds = list.stream().map(CeProduct::getId).collect(Collectors.toList());
        Map<Long, Integer> stockMap = new HashMap<>();
        if (!productIds.isEmpty()) {
            skuService.list(new LambdaQueryWrapper<CeSku>()
                    .in(CeSku::getProductId, productIds))
                    .stream()
                    .collect(Collectors.groupingBy(CeSku::getProductId))
                    .forEach((pid, skus) ->
                            stockMap.put(pid, skus.stream()
                                    .mapToInt(s -> s.getStock() != null ? s.getStock() : 0).sum()));
        }

        List<Map<String, Object>> enriched = list.stream().map(product -> {
            Map<String, Object> map = new LinkedHashMap<>();
            map.put("id", product.getId());
            map.put("shopId", product.getShopId());
            map.put("categoryId", product.getMenuGroupId());
            map.put("name", product.getName());
            map.put("image", product.getImage());
            map.put("description", product.getDescription());
            map.put("price", product.getPrice());
            map.put("status", product.getStatus());
            map.put("sort", product.getSort());
            map.put("monthlySales", product.getMonthlySales());
            map.put("createTime", product.getCreateTime());
            map.put("updateTime", product.getUpdateTime());
            map.put("categoryName", catNameMap.get(product.getMenuGroupId()));
            map.put("stock", stockMap.getOrDefault(product.getId(), 0));
            return map;
        }).collect(Collectors.toList());

        TableDataInfo dataTable = getDataTable(list);
        dataTable.setRows(enriched);
        return dataTable;
    }

    @GetMapping("/{id}")
    public AjaxResult getProduct(@PathVariable Long id) {
        Long merchantId = getCurrentMerchantId();
        Long shopId = getCurrentShopId();
        ProductResponse response = productService.getProduct(merchantId, shopId, id);

        List<CeSpec> specs = specService.list(new LambdaQueryWrapper<CeSpec>()
                .eq(CeSpec::getProductId, id)
                .orderByAsc(CeSpec::getSort));

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", response.getId());
        result.put("shopId", response.getShopId());
        result.put("categoryId", response.getMenuGroupId());
        result.put("categoryName", response.getCategoryName());
        result.put("name", response.getName());
        result.put("description", response.getDescription());
        result.put("image", response.getImage());
        result.put("price", response.getPrice());
        result.put("status", response.getStatus());
        result.put("sort", response.getSortOrder());
        result.put("createTime", response.getCreateTime());
        result.put("updateTime", response.getUpdateTime());

        List<Map<String, Object>> skuResultList = new ArrayList<>();
        if (response.getSkus() != null) {
            for (ProductResponse.SkuResponse sku : response.getSkus()) {
                Map<String, Object> skuMap = new LinkedHashMap<>();
                skuMap.put("id", sku.getId());
                skuMap.put("price", sku.getPrice());
                skuMap.put("stock", sku.getStock());
                skuMap.put("status", sku.getStatus());
                skuMap.put("specValues", sku.getSpecCombination());
                skuResultList.add(skuMap);
            }
        }
        result.put("skuList", skuResultList);

        List<Map<String, Object>> specGroupList = new ArrayList<>();
        for (CeSpec spec : specs) {
            Map<String, Object> specMap = new LinkedHashMap<>();
            specMap.put("id", spec.getId());
            specMap.put("name", spec.getName());
            specMap.put("sort", spec.getSort());
            specGroupList.add(specMap);
        }
        result.put("specGroups", specGroupList);

        return success(result);
    }

    @PostMapping
    public AjaxResult addProduct(@RequestBody Map<String, Object> params) {
        Long merchantId = getCurrentMerchantId();
        Long shopId = getCurrentShopId();

        ProductRequest.ProductRequestBuilder reqBuilder = ProductRequest.builder()
                .menuGroupId(Long.valueOf(params.get("categoryId").toString()))
                .name(params.get("name").toString())
                .description(params.get("description") != null ? params.get("description").toString() : null)
                .image(params.get("image") != null ? params.get("image").toString() : null)
                .sortOrder(params.get("sort") != null ? Integer.valueOf(params.get("sort").toString()) : 0);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> skuList = (List<Map<String, Object>>) params.get("skuList");
        if (skuList != null && !skuList.isEmpty()) {
            Map<String, Object> firstSku = skuList.get(0);
            if (firstSku.get("price") != null) {
                reqBuilder.price(new BigDecimal(firstSku.get("price").toString()));
            }
            if (firstSku.get("stock") != null) {
                reqBuilder.stock(Integer.valueOf(firstSku.get("stock").toString()));
            }
        } else {
            if (params.get("price") != null) {
                reqBuilder.price(new BigDecimal(params.get("price").toString()));
            }
            reqBuilder.stock(0);
        }

        ProductResponse response = productService.createProduct(merchantId, shopId, reqBuilder.build());

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> specGroups = (List<Map<String, Object>>) params.get("specGroups");
        if (specGroups != null && !specGroups.isEmpty()) {
            List<SpecGroupRequest> specRequests = specGroups.stream()
                    .filter(sg -> sg.get("values") != null && !((List<?>) sg.get("values")).isEmpty())
                    .map(sg -> SpecGroupRequest.builder()
                            .name(sg.get("name").toString())
                            .values((List<String>) sg.get("values"))
                            .build())
                    .collect(Collectors.toList());
            if (!specRequests.isEmpty()) {
                skuService.saveSpecs(merchantId, shopId, response.getId(), specRequests);
                updateSkuPricesFromList(response.getId(), skuList);
            }
        }

        return success(response);
    }

    @PutMapping
    public AjaxResult updateProduct(@RequestBody Map<String, Object> params) {
        Long merchantId = getCurrentMerchantId();
        Long shopId = getCurrentShopId();
        Long productId = Long.valueOf(params.get("id").toString());

        ProductRequest.ProductRequestBuilder reqBuilder = ProductRequest.builder()
                .menuGroupId(params.get("categoryId") != null ? Long.valueOf(params.get("categoryId").toString()) : null)
                .name(params.get("name") != null ? params.get("name").toString() : null)
                .description(params.get("description") != null ? params.get("description").toString() : null)
                .image(params.get("image") != null ? params.get("image").toString() : null)
                .sortOrder(params.get("sort") != null ? Integer.valueOf(params.get("sort").toString()) : null);

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> skuList = (List<Map<String, Object>>) params.get("skuList");
        if (skuList != null && !skuList.isEmpty()) {
            Map<String, Object> firstSku = skuList.get(0);
            if (firstSku.get("price") != null) {
                reqBuilder.price(new BigDecimal(firstSku.get("price").toString()));
            }
            if (firstSku.get("stock") != null) {
                reqBuilder.stock(Integer.valueOf(firstSku.get("stock").toString()));
            }
        }

        productService.updateProduct(merchantId, shopId, productId, reqBuilder.build());

        @SuppressWarnings("unchecked")
        List<Map<String, Object>> specGroups = (List<Map<String, Object>>) params.get("specGroups");
        if (specGroups != null) {
            List<SpecGroupRequest> specRequests = specGroups.stream()
                    .filter(sg -> sg.get("values") != null && !((List<?>) sg.get("values")).isEmpty())
                    .map(sg -> SpecGroupRequest.builder()
                            .name(sg.get("name").toString())
                            .values((List<String>) sg.get("values"))
                            .build())
                    .collect(Collectors.toList());
            if (!specRequests.isEmpty()) {
                skuService.saveSpecs(merchantId, shopId, productId, specRequests);
                updateSkuPricesFromList(productId, skuList);
            }
        }

        return success();
    }

    @DeleteMapping("/{ids}")
    public AjaxResult deleteProduct(@PathVariable Long[] ids) {
        Long merchantId = getCurrentMerchantId();
        Long shopId = getCurrentShopId();
        for (Long id : ids) {
            productService.deleteProduct(merchantId, shopId, id);
        }
        return success();
    }

    @PutMapping("/status")
    public AjaxResult updateStatus(@RequestBody Map<String, Object> params) {
        Long merchantId = getCurrentMerchantId();
        Long shopId = getCurrentShopId();
        Long productId = Long.valueOf(params.get("productId").toString());
        Integer status = Integer.valueOf(params.get("status").toString());

        CeProduct product = productService.getOne(new LambdaQueryWrapper<CeProduct>()
                .eq(CeProduct::getId, productId)
                .eq(CeProduct::getShopId, shopId));
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        product.setStatus(status);
        productService.updateById(product);
        return success();
    }

    private void updateSkuPricesFromList(Long productId, List<Map<String, Object>> skuList) {
        if (skuList == null || skuList.size() <= 1) {
            return;
        }
        List<CeSku> savedSkus = skuService.list(new LambdaQueryWrapper<CeSku>()
                .eq(CeSku::getProductId, productId)
                .orderByAsc(CeSku::getId));
        for (int i = 0; i < Math.min(savedSkus.size(), skuList.size()); i++) {
            CeSku sku = savedSkus.get(i);
            Map<String, Object> skuData = skuList.get(i);
            if (skuData.get("price") != null) {
                sku.setPrice(new BigDecimal(skuData.get("price").toString()));
            }
            if (skuData.get("stock") != null) {
                sku.setStock(Integer.valueOf(skuData.get("stock").toString()));
            }
            skuService.updateById(sku);
        }
    }
}
