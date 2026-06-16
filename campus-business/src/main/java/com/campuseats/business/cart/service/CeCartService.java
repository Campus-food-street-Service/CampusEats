package com.campuseats.business.cart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.cart.domain.CeCart;
import com.campuseats.business.cart.mapper.CeCartMapper;
import com.campuseats.business.common.dto.CartAddRequest;
import com.campuseats.business.common.dto.CartListResponse;
import com.campuseats.business.common.dto.CartUpdateRequest;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.shop.domain.CeProduct;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.domain.CeSku;
import com.campuseats.business.shop.service.CeProductService;
import com.campuseats.business.shop.service.CeShopService;
import com.campuseats.business.shop.service.CeSkuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 购物车 Service
 * <p>Migrated from JPA CartService to MyBatis-Plus style.</p>
 */
@Service
public class CeCartService extends ServiceImpl<CeCartMapper, CeCart> {

    private static final int PRODUCT_STATUS_ON_SALE = 1;
    private static final int SKU_STATUS_ENABLED = 1;

    @Autowired
    private CeProductService productService;

    @Autowired
    private CeSkuService skuService;

    @Autowired
    private CeShopService shopService;

    @Transactional
    public CartListResponse.CartItemResponse addItem(Long userId, CartAddRequest request) {
        CeProduct product = productService.getById(request.getProductId());
        if (product == null) {
            throw new BusinessException("商品不存在");
        }
        if (product.getStatus() == null || product.getStatus() != PRODUCT_STATUS_ON_SALE) {
            throw new BusinessException("商品已下架");
        }

        Long skuId = request.getSkuId();
        BigDecimal currentPrice;

        if (skuId != null) {
            CeSku sku = skuService.getById(skuId);
            if (sku == null) {
                throw new BusinessException("SKU不存在");
            }
            if (!sku.getProductId().equals(product.getId())) {
                throw new BusinessException("SKU不属于该商品");
            }
            if (sku.getStatus() == null || sku.getStatus() != SKU_STATUS_ENABLED) {
                throw new BusinessException("该规格已禁用");
            }
            currentPrice = sku.getPrice();
        } else {
            List<CeSku> skus = skuService.list(new LambdaQueryWrapper<CeSku>()
                    .eq(CeSku::getProductId, product.getId())
                    .eq(CeSku::getStatus, SKU_STATUS_ENABLED));
            if (skus.size() == 1) {
                skuId = skus.get(0).getId();
                currentPrice = skus.get(0).getPrice();
            } else {
                currentPrice = product.getPrice();
            }
        }

        CeCart existing = getOne(new LambdaQueryWrapper<CeCart>()
                .eq(CeCart::getUserId, userId)
                .eq(CeCart::getProductId, product.getId())
                .eq(skuId != null, CeCart::getSkuId, skuId)
                .isNull(skuId == null, CeCart::getSkuId));

        CeCart cart;
        if (existing != null) {
            cart = existing;
            cart.setQuantity(cart.getQuantity() + request.getQuantity());
            cart.setAddedPrice(currentPrice);
            updateById(cart);
        } else {
            cart = new CeCart();
            cart.setUserId(userId);
            cart.setProductId(product.getId());
            cart.setSkuId(skuId);
            cart.setQuantity(request.getQuantity());
            cart.setSelected(true);
            cart.setAddedPrice(currentPrice);
            save(cart);
        }

        return toCartItemResponse(cart);
    }

    @Transactional
    public CartListResponse.CartItemResponse updateItem(Long userId, Long cartId, CartUpdateRequest request) {
        CeCart cart = findAndValidateOwnership(userId, cartId);

        if (request.getQuantity() != null) {
            cart.setQuantity(request.getQuantity());
        }
        if (request.getSelected() != null) {
            cart.setSelected(request.getSelected());
        }

        updateById(cart);
        return toCartItemResponse(cart);
    }

    @Transactional
    public void deleteItem(Long userId, Long cartId) {
        CeCart cart = findAndValidateOwnership(userId, cartId);
        removeById(cart.getId());
    }

    @Transactional
    public void clearCart(Long userId) {
        remove(new LambdaQueryWrapper<CeCart>().eq(CeCart::getUserId, userId));
    }

    @Transactional
    public void selectAll(Long userId, Boolean selected) {
        baseMapper.updateSelectedByUserId(userId, selected);
    }

    @Transactional(readOnly = true)
    public CartListResponse listCart(Long userId) {
        List<CeCart> carts = list(new LambdaQueryWrapper<CeCart>()
                .eq(CeCart::getUserId, userId)
                .orderByDesc(CeCart::getCreateTime));

        if (carts.isEmpty()) {
            return CartListResponse.builder()
                    .shops(List.of())
                    .totalQuantity(0)
                    .selectedQuantity(0)
                    .build();
        }

        Set<Long> productIds = carts.stream().map(CeCart::getProductId).collect(Collectors.toSet());
        Set<Long> skuIds = carts.stream().map(CeCart::getSkuId).filter(Objects::nonNull).collect(Collectors.toSet());

        Map<Long, CeProduct> productMap = productService.listByIds(productIds).stream()
                .collect(Collectors.toMap(CeProduct::getId, p -> p));

        Map<Long, CeSku> skuMap = skuIds.isEmpty() ? Map.of()
                : skuService.listByIds(skuIds).stream()
                        .collect(Collectors.toMap(CeSku::getId, s -> s));

        Set<Long> shopIds = productMap.values().stream()
                .map(CeProduct::getShopId).collect(Collectors.toSet());
        Map<Long, CeShop> shopMap = shopIds.isEmpty() ? Map.of()
                : shopService.listByIds(shopIds).stream()
                        .collect(Collectors.toMap(CeShop::getId, s -> s));

        List<CartListResponse.CartItemResponse> items = carts.stream()
                .map(cart -> buildCartItem(cart, productMap, skuMap))
                .collect(Collectors.toList());

        Map<Long, List<CartListResponse.CartItemResponse>> itemsByShop = new LinkedHashMap<>();
        for (CartListResponse.CartItemResponse item : items) {
            CeProduct product = productMap.get(item.getProductId());
            if (product == null) continue;
            Long shopId = product.getShopId();
            itemsByShop.computeIfAbsent(shopId, k -> new ArrayList<>()).add(item);
        }

        List<CartListResponse.ShopCartGroup> shopGroups = new ArrayList<>();
        for (Map.Entry<Long, List<CartListResponse.CartItemResponse>> entry : itemsByShop.entrySet()) {
            CeShop shop = shopMap.get(entry.getKey());
            shopGroups.add(CartListResponse.ShopCartGroup.builder()
                    .shopId(entry.getKey())
                    .shopName(shop != null ? shop.getName() : "未知店铺")
                    .shopLogo(shop != null ? shop.getLogo() : null)
                    .items(entry.getValue())
                    .build());
        }

        int totalQuantity = items.size();
        int selectedQuantity = (int) items.stream().filter(i -> Boolean.TRUE.equals(i.getSelected())).count();

        return CartListResponse.builder()
                .shops(shopGroups)
                .totalQuantity(totalQuantity)
                .selectedQuantity(selectedQuantity)
                .build();
    }

    private CeCart findAndValidateOwnership(Long userId, Long cartId) {
        CeCart cart = getOne(new LambdaQueryWrapper<CeCart>()
                .eq(CeCart::getId, cartId)
                .eq(CeCart::getUserId, userId));
        if (cart == null) {
            throw new BusinessException("购物车项不存在或无权操作");
        }
        return cart;
    }

    private CartListResponse.CartItemResponse toCartItemResponse(CeCart cart) {
        CartListResponse.CartItemResponse.CartItemResponseBuilder builder = CartListResponse.CartItemResponse.builder()
                .id(cart.getId())
                .productId(cart.getProductId())
                .skuId(cart.getSkuId())
                .quantity(cart.getQuantity())
                .selected(cart.getSelected())
                .addedPrice(cart.getAddedPrice());

        CeProduct product = productService.getById(cart.getProductId());
        if (product != null) {
            builder.productName(product.getName())
                    .productImage(product.getImage())
                    .productOnSale(product.getStatus() != null && product.getStatus() == PRODUCT_STATUS_ON_SALE);

            if (cart.getSkuId() != null) {
                CeSku sku = skuService.getById(cart.getSkuId());
                if (sku != null) {
                    builder.skuName(sku.getSpecValues())
                            .currentPrice(sku.getPrice())
                            .currentStock(sku.getStock())
                            .outOfStock(sku.getStock() == null || sku.getStock() <= 0)
                            .priceChanged(cart.getAddedPrice() != null
                                    && cart.getAddedPrice().compareTo(sku.getPrice()) != 0);
                }
            } else {
                builder.currentPrice(product.getPrice())
                        .priceChanged(cart.getAddedPrice() != null
                                && cart.getAddedPrice().compareTo(product.getPrice()) != 0);
            }
        }

        return builder.build();
    }

    private CartListResponse.CartItemResponse buildCartItem(CeCart cart,
                                                             Map<Long, CeProduct> productMap,
                                                             Map<Long, CeSku> skuMap) {
        CartListResponse.CartItemResponse.CartItemResponseBuilder builder = CartListResponse.CartItemResponse.builder()
                .id(cart.getId())
                .productId(cart.getProductId())
                .skuId(cart.getSkuId())
                .quantity(cart.getQuantity())
                .selected(cart.getSelected())
                .addedPrice(cart.getAddedPrice());

        CeProduct product = productMap.get(cart.getProductId());
        if (product == null) {
            return builder.build();
        }

        builder.productName(product.getName())
                .productImage(product.getImage())
                .productOnSale(product.getStatus() != null && product.getStatus() == PRODUCT_STATUS_ON_SALE);

        if (cart.getSkuId() != null) {
            CeSku sku = skuMap.get(cart.getSkuId());
            if (sku != null) {
                builder.skuName(sku.getSpecValues())
                        .currentPrice(sku.getPrice())
                        .currentStock(sku.getStock())
                        .outOfStock(sku.getStock() == null || sku.getStock() <= 0)
                        .priceChanged(cart.getAddedPrice() != null
                                && cart.getAddedPrice().compareTo(sku.getPrice()) != 0);
            }
        } else {
            builder.currentPrice(product.getPrice())
                    .priceChanged(cart.getAddedPrice() != null
                            && cart.getAddedPrice().compareTo(product.getPrice()) != 0);
        }

        return builder.build();
    }
}
