package com.campuseats.business.shop.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.common.dto.*;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.shop.domain.CeProduct;
import com.campuseats.business.shop.domain.CeProductCategory;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.domain.CeSku;
import com.campuseats.business.shop.domain.CeSpec;
import com.campuseats.business.shop.mapper.CeProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 商品 Service
 * <p>
 * Merges business logic from:
 * - ProductService (merchant CRUD)
 * - PublicProductService (public queries)
 * </p>
 */
@Service
public class CeProductService extends ServiceImpl<CeProductMapper, CeProduct> {

    private static final int PRODUCT_STATUS_ON_SALE = 1;
    private static final int SKU_STATUS_ENABLED = 1;

    @Autowired
    private CeSkuService skuService;

    @Autowired
    private CeShopService shopService;

    @Autowired
    private CeProductCategoryService categoryService;

    @Autowired
    @Lazy
    private CeSpecService specService;

    // ==================== Merchant Operations ====================

    @Transactional
    public ProductResponse createProduct(Long merchantId, Long shopId, ProductRequest request) {
        shopService.findShopOwnedBy(shopId, merchantId);
        categoryService.findCategoryInShop(request.getMenuGroupId(), shopId);

        CeProduct product = new CeProduct();
        product.setShopId(shopId);
        product.setMenuGroupId(request.getMenuGroupId());
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setImage(request.getImage());
        product.setPrice(request.getPrice());
        product.setStatus(PRODUCT_STATUS_ON_SALE);
        product.setSort(request.getSortOrder() != null ? request.getSortOrder() : 0);
        save(product);

        CeSku defaultSku = new CeSku();
        defaultSku.setProductId(product.getId());
        defaultSku.setSpecValues("{}");
        defaultSku.setPrice(request.getPrice());
        defaultSku.setStock(request.getStock() != null ? request.getStock() : 0);
        defaultSku.setStatus(SKU_STATUS_ENABLED);
        skuService.save(defaultSku);

        return toProductResponse(product);
    }

    @Transactional(readOnly = true)
    public PageResponse<ProductResponse> listProducts(Long merchantId, Long shopId, Long menuGroupId,
                                                       String status, String keyword, int page, int size) {
        shopService.findShopOwnedBy(shopId, merchantId);

        LambdaQueryWrapper<CeProduct> wrapper = new LambdaQueryWrapper<CeProduct>()
                .eq(CeProduct::getShopId, shopId);
        if (menuGroupId != null) {
            wrapper.eq(CeProduct::getMenuGroupId, menuGroupId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(CeProduct::getStatus, Integer.valueOf(status));
        }
        if (keyword != null && !keyword.isBlank()) {
            wrapper.like(CeProduct::getName, keyword.trim());
        }
        wrapper.orderByAsc(CeProduct::getSort).orderByDesc(CeProduct::getCreateTime);

        Page<CeProduct> productPage = page(new Page<>(Math.max(page, 1), size), wrapper);
        List<ProductResponse> records = productPage.getRecords().stream()
                .map(this::toProductResponse)
                .collect(Collectors.toList());

        return PageResponse.<ProductResponse>builder()
                .records(records)
                .total(productPage.getTotal())
                .page(page)
                .size(size)
                .pages(productPage.getPages())
                .build();
    }

    @Transactional(readOnly = true)
    public ProductResponse getProduct(Long merchantId, Long shopId, Long productId) {
        shopService.findShopOwnedBy(shopId, merchantId);
        CeProduct product = findProductInShop(productId, shopId);
        return toProductResponse(product);
    }

    @Transactional
    public ProductResponse updateProduct(Long merchantId, Long shopId, Long productId, ProductRequest request) {
        shopService.findShopOwnedBy(shopId, merchantId);
        CeProduct product = findProductInShop(productId, shopId);

        if (request.getMenuGroupId() != null) {
            categoryService.findCategoryInShop(request.getMenuGroupId(), shopId);
            product.setMenuGroupId(request.getMenuGroupId());
        }
        if (request.getName() != null) {
            product.setName(request.getName());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (request.getImage() != null) {
            product.setImage(request.getImage());
        }
        if (request.getPrice() != null) {
            product.setPrice(request.getPrice());
        }
        if (request.getSortOrder() != null) {
            product.setSort(request.getSortOrder());
        }
        updateById(product);

        if (request.getPrice() != null) {
            List<CeSku> enabledSkus = skuService.list(new LambdaQueryWrapper<CeSku>()
                    .eq(CeSku::getProductId, productId)
                    .eq(CeSku::getStatus, SKU_STATUS_ENABLED));
            if (enabledSkus.size() == 1) {
                CeSku sku = enabledSkus.get(0);
                sku.setPrice(request.getPrice());
                if (request.getStock() != null) {
                    sku.setStock(request.getStock());
                }
                skuService.updateById(sku);
            }
        }

        return toProductResponse(product);
    }

    @Transactional
    public void deleteProduct(Long merchantId, Long shopId, Long productId) {
        shopService.findShopOwnedBy(shopId, merchantId);
        CeProduct product = findProductInShop(productId, shopId);

        // Delete all SKUs
        skuService.remove(new LambdaQueryWrapper<CeSku>().eq(CeSku::getProductId, productId));

        // Delete specs
        specService.remove(new LambdaQueryWrapper<CeSpec>().eq(CeSpec::getProductId, productId));

        removeById(product.getId());
    }

    @Transactional
    public ProductResponse toggleStatus(Long merchantId, Long shopId, Long productId) {
        shopService.findShopOwnedBy(shopId, merchantId);
        CeProduct product = findProductInShop(productId, shopId);

        product.setStatus(product.getStatus() != null && product.getStatus() == 1 ? 0 : 1);
        updateById(product);
        return toProductResponse(product);
    }

    // ==================== Public Operations ====================

    @Transactional(readOnly = true)
    public ShopProductGroupResponse getShopProducts(Long shopId) {
        CeShop shop = shopService.getOne(new LambdaQueryWrapper<CeShop>()
                .eq(CeShop::getId, shopId)
                .eq(CeShop::getStatus, 1));
        if (shop == null) {
            throw new BusinessException("店铺不存在");
        }

        List<CeProduct> products = list(new LambdaQueryWrapper<CeProduct>()
                .eq(CeProduct::getShopId, shopId)
                .eq(CeProduct::getStatus, PRODUCT_STATUS_ON_SALE)
                .orderByAsc(CeProduct::getSort)
                .orderByDesc(CeProduct::getCreateTime));

        List<CeProductCategory> categories = categoryService.list(
                new LambdaQueryWrapper<CeProductCategory>()
                        .eq(CeProductCategory::getShopId, shopId)
                        .orderByAsc(CeProductCategory::getSort));

        List<Long> productIds = products.stream().map(CeProduct::getId).collect(Collectors.toList());
        Map<Long, List<CeSku>> skusByProduct = productIds.isEmpty() ? Map.of()
                : skuService.list(new LambdaQueryWrapper<CeSku>()
                        .in(CeSku::getProductId, productIds)
                        .eq(CeSku::getStatus, SKU_STATUS_ENABLED))
                        .stream()
                        .collect(Collectors.groupingBy(CeSku::getProductId));

        Map<Long, String> categoryNames = categories.stream()
                .collect(Collectors.toMap(CeProductCategory::getId, CeProductCategory::getName, (a, b) -> a));

        Map<Long, List<PublicProductResponse>> productsByCategory = new LinkedHashMap<>();
        for (CeProduct product : products) {
            PublicProductResponse pr = toPublicProductResponse(product, shop,
                    skusByProduct.getOrDefault(product.getId(), List.of()));
            Long catId = product.getMenuGroupId();
            if (catId != null) {
                pr.setCategoryName(categoryNames.getOrDefault(catId, null));
            }
            productsByCategory.computeIfAbsent(catId, k -> new ArrayList<>()).add(pr);
        }

        List<ShopProductGroupResponse.CategoryProductGroup> categoryGroups = new ArrayList<>();
        for (CeProductCategory cat : categories) {
            List<PublicProductResponse> catProducts = productsByCategory.getOrDefault(cat.getId(), List.of());
            categoryGroups.add(ShopProductGroupResponse.CategoryProductGroup.builder()
                    .menuGroupId(cat.getId())
                    .categoryName(cat.getName())
                    .sortOrder(cat.getSort())
                    .products(catProducts)
                    .build());
        }

        List<PublicProductResponse> uncategorized = productsByCategory.getOrDefault(null, List.of());
        if (!uncategorized.isEmpty()) {
            categoryGroups.add(ShopProductGroupResponse.CategoryProductGroup.builder()
                    .menuGroupId(null)
                    .categoryName("未分类")
                    .sortOrder(Integer.MAX_VALUE)
                    .products(uncategorized)
                    .build());
        }

        return ShopProductGroupResponse.builder()
                .shopId(shop.getId())
                .shopName(shop.getName())
                .shopLogo(shop.getLogo())
                .shopDescription(shop.getDescription())
                .categories(categoryGroups)
                .build();
    }

    @Transactional(readOnly = true)
    public PublicProductResponse getProductDetail(Long productId) {
        CeProduct product = getById(productId);
        if (product == null || product.getStatus() == null || product.getStatus() != PRODUCT_STATUS_ON_SALE) {
            throw new BusinessException("商品不存在");
        }

        CeShop shop = shopService.getOne(new LambdaQueryWrapper<CeShop>()
                .eq(CeShop::getId, product.getShopId())
                .eq(CeShop::getStatus, 1));
        if (shop == null) {
            throw new BusinessException("店铺不存在");
        }

        List<CeSku> skus = skuService.list(new LambdaQueryWrapper<CeSku>()
                .eq(CeSku::getProductId, productId)
                .eq(CeSku::getStatus, SKU_STATUS_ENABLED));

        PublicProductResponse response = toPublicProductResponse(product, shop, skus);

        if (product.getMenuGroupId() != null) {
            CeProductCategory category = categoryService.getById(product.getMenuGroupId());
            if (category != null) {
                response.setCategoryName(category.getName());
            }
        }

        return response;
    }

    @Transactional(readOnly = true)
    public PageResponse<PublicProductResponse> searchProducts(String keyword, int page, int size) {
        if (keyword == null || keyword.isBlank()) {
            return PageResponse.<PublicProductResponse>builder()
                    .records(List.of()).total(0).page(page).size(size).pages(0).build();
        }

        LambdaQueryWrapper<CeProduct> wrapper = new LambdaQueryWrapper<CeProduct>()
                .eq(CeProduct::getStatus, PRODUCT_STATUS_ON_SALE)
                .like(CeProduct::getName, keyword.trim())
                .orderByAsc(CeProduct::getSort)
                .orderByDesc(CeProduct::getCreateTime);

        Page<CeProduct> productPage = page(new Page<>(Math.max(page, 1), size), wrapper);
        List<CeProduct> products = productPage.getRecords();

        if (products.isEmpty()) {
            return PageResponse.<PublicProductResponse>builder()
                    .records(List.of()).total(0).page(page).size(size).pages(0).build();
        }

        List<Long> productIds = products.stream().map(CeProduct::getId).collect(Collectors.toList());
        List<Long> shopIds = products.stream().map(CeProduct::getShopId).distinct().collect(Collectors.toList());

        Map<Long, List<CeSku>> skusByProduct = skuService.list(new LambdaQueryWrapper<CeSku>()
                .in(CeSku::getProductId, productIds)
                .eq(CeSku::getStatus, SKU_STATUS_ENABLED))
                .stream()
                .collect(Collectors.groupingBy(CeSku::getProductId));

        Map<Long, CeShop> shops = shopService.listByIds(shopIds).stream()
                .collect(Collectors.toMap(CeShop::getId, s -> s));

        Set<Long> categoryIds = products.stream()
                .map(CeProduct::getMenuGroupId).filter(Objects::nonNull).collect(Collectors.toSet());
        Map<Long, String> categoryNames = new HashMap<>();
        if (!categoryIds.isEmpty()) {
            categoryService.listByIds(categoryIds).forEach(
                    c -> categoryNames.put(c.getId(), c.getName()));
        }

        List<PublicProductResponse> records = products.stream()
                .map(product -> {
                    CeShop shop = shops.get(product.getShopId());
                    PublicProductResponse resp = toPublicProductResponse(product, shop,
                            skusByProduct.getOrDefault(product.getId(), List.of()));
                    if (product.getMenuGroupId() != null) {
                        resp.setCategoryName(categoryNames.get(product.getMenuGroupId()));
                    }
                    return resp;
                })
                .collect(Collectors.toList());

        return PageResponse.<PublicProductResponse>builder()
                .records(records)
                .total(productPage.getTotal())
                .page(page)
                .size(size)
                .pages(productPage.getPages())
                .build();
    }

    // ==================== Internal Helpers ====================

    public CeProduct findProductInShop(Long productId, Long shopId) {
        CeProduct product = getOne(new LambdaQueryWrapper<CeProduct>()
                .eq(CeProduct::getId, productId)
                .eq(CeProduct::getShopId, shopId));
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        return product;
    }

    private ProductResponse toProductResponse(CeProduct product) {
        String categoryName = null;
        if (product.getMenuGroupId() != null) {
            CeProductCategory cat = categoryService.getById(product.getMenuGroupId());
            if (cat != null) {
                categoryName = cat.getName();
            }
        }

        List<CeSku> skus = skuService.list(new LambdaQueryWrapper<CeSku>()
                .eq(CeSku::getProductId, product.getId())
                .orderByAsc(CeSku::getId));

        List<ProductResponse.SkuResponse> skuResponses = skus.stream()
                .map(this::toSkuResponse)
                .collect(Collectors.toList());

        return ProductResponse.builder()
                .id(product.getId())
                .shopId(product.getShopId())
                .menuGroupId(product.getMenuGroupId())
                .categoryName(categoryName)
                .name(product.getName())
                .description(product.getDescription())
                .image(product.getImage())
                .price(product.getPrice())
                .status(product.getStatus() != null ? String.valueOf(product.getStatus()) : null)
                .sortOrder(product.getSort())
                .createTime(product.getCreateTime())
                .updateTime(product.getUpdateTime())
                .skus(skuResponses)
                .build();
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

    private PublicProductResponse toPublicProductResponse(CeProduct product, CeShop shop, List<CeSku> skus) {
        List<PublicProductResponse.PublicSkuResponse> skuResponses = skus.stream()
                .map(sku -> PublicProductResponse.PublicSkuResponse.builder()
                        .id(sku.getId())
                        .name(sku.getSpecValues())
                        .price(sku.getPrice())
                        .stock(sku.getStock())
                        .outOfStock(sku.getStock() == null || sku.getStock() <= 0)
                        .specCombination(sku.getSpecValues())
                        .build())
                .collect(Collectors.toList());

        return PublicProductResponse.builder()
                .id(product.getId())
                .shopId(product.getShopId())
                .shopName(shop != null ? shop.getName() : null)
                .shopLogo(shop != null ? shop.getLogo() : null)
                .menuGroupId(product.getMenuGroupId())
                .name(product.getName())
                .description(product.getDescription())
                .image(product.getImage())
                .price(product.getPrice())
                .sortOrder(product.getSort())
                .skus(skuResponses)
                .build();
    }
}
