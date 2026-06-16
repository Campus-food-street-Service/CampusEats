package com.campuseats.business.order.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.address.domain.CeAddress;
import com.campuseats.business.address.service.CeAddressService;
import com.campuseats.business.cart.domain.CeCart;
import com.campuseats.business.cart.service.CeCartService;
import com.campuseats.business.common.dto.*;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.location.domain.CeBuilding;
import com.campuseats.business.location.domain.CeCampus;
import com.campuseats.business.location.mapper.CeBuildingMapper;
import com.campuseats.business.location.mapper.CeCampusMapper;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.domain.CeOrderItem;
import com.campuseats.business.order.mapper.CeOrderItemMapper;
import com.campuseats.business.order.mapper.CeOrderMapper;
import com.campuseats.business.shop.domain.CeProduct;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.domain.CeSku;
import com.campuseats.business.shop.service.CeProductService;
import com.campuseats.business.shop.service.CeShopService;
import com.campuseats.business.shop.service.CeSkuService;
import com.campuseats.business.stock.service.CeStockService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 订单 Service
 * <p>Migrated from JPA OrderService to MyBatis-Plus style.</p>
 */
@Slf4j
@Service
public class CeOrderService extends ServiceImpl<CeOrderMapper, CeOrder> implements ICeOrderService {

    private static final int PRODUCT_STATUS_ON_SALE = 1;
    private static final int SKU_STATUS_ENABLED = 1;
    private static final String ORDER_STATUS_PENDING_PAY = "0";
    private static final int ORDER_TIMEOUT_MINUTES = 30;
    private static final String ORDER_EXPIRE_KEY_PREFIX = "order:expire:";

    @Autowired
    private CeOrderItemMapper orderItemMapper;

    @Autowired
    private CeCartService cartService;

    @Autowired
    private CeProductService productService;

    @Autowired
    private CeSkuService skuService;

    @Autowired
    private CeShopService shopService;

    @Autowired
    private CeAddressService addressService;

    @Autowired
    private CeBuildingMapper buildingMapper;

    @Autowired
    private CeCampusMapper campusMapper;

    @Autowired
    private CeStockService stockService;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private com.campuseats.business.coupon.service.CouponService couponService;

    // ==================== Order Preview ====================

    @Transactional(readOnly = true)
    public OrderPreviewResponse preview(Long userId) {
        List<CeCart> carts = cartService.list(new LambdaQueryWrapper<CeCart>()
                .eq(CeCart::getUserId, userId)
                .orderByDesc(CeCart::getCreateTime));
        List<CeCart> selectedCarts = carts.stream()
                .filter(c -> Boolean.TRUE.equals(c.getSelected()))
                .collect(Collectors.toList());

        if (selectedCarts.isEmpty()) {
            throw new BusinessException("请先选择购物车商品");
        }

        Map<Long, CeProduct> productMap = loadProductMap(selectedCarts);
        Map<Long, CeSku> skuMap = loadSkuMap(selectedCarts);
        Map<Long, CeShop> shopMap = loadShopMap(productMap.values());

        Map<Long, List<OrderPreviewResponse.ItemPreview>> itemsByShop = new LinkedHashMap<>();

        for (CeCart cart : selectedCarts) {
            CeProduct product = productMap.get(cart.getProductId());
            if (product == null) continue;
            OrderPreviewResponse.ItemPreview item = buildItemPreview(cart, product, skuMap);
            itemsByShop.computeIfAbsent(product.getShopId(), k -> new ArrayList<>()).add(item);
        }

        List<OrderPreviewResponse.ShopPreview> shopPreviews = new ArrayList<>();
        BigDecimal totalAmount = BigDecimal.ZERO;
        BigDecimal deliveryFee = BigDecimal.ZERO;

        for (Map.Entry<Long, List<OrderPreviewResponse.ItemPreview>> entry : itemsByShop.entrySet()) {
            CeShop shop = shopMap.get(entry.getKey());
            BigDecimal shopTotal = entry.getValue().stream()
                    .map(OrderPreviewResponse.ItemPreview::getSubtotal)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal shopDeliveryFee = (shop != null && shop.getDeliveryFee() != null) ? shop.getDeliveryFee() : BigDecimal.ZERO;

            shopPreviews.add(OrderPreviewResponse.ShopPreview.builder()
                    .shopId(entry.getKey())
                    .shopName(shop != null ? shop.getName() : "未知店铺")
                    .shopLogo(shop != null ? shop.getLogo() : null)
                    .items(entry.getValue())
                    .shopTotal(shopTotal)
                    .build());
            totalAmount = totalAmount.add(shopTotal);
            deliveryFee = deliveryFee.add(shopDeliveryFee);
        }

        BigDecimal discountAmount = BigDecimal.ZERO;
        BigDecimal payAmount = totalAmount.add(deliveryFee).subtract(discountAmount);

        // Default address
        OrderPreviewResponse.AddressSnapshot addressSnapshot = null;
        List<CeAddress> addresses = addressService.list(new LambdaQueryWrapper<CeAddress>()
                .eq(CeAddress::getUserId, userId));
        CeAddress defaultAddr = addresses.stream()
                .filter(a -> Boolean.TRUE.equals(a.getIsDefault()))
                .findFirst()
                .orElse(addresses.isEmpty() ? null : addresses.get(0));

        if (defaultAddr != null) {
            CeBuilding building = buildingMapper.selectById(defaultAddr.getBuildingId());
            CeCampus campus = (building != null) ? campusMapper.selectById(building.getCampusId()) : null;
            String fullAddress = (campus != null ? campus.getCampusName() : "") + " "
                    + (building != null ? building.getBuildingName() : "") + " "
                    + (defaultAddr.getDetail() != null ? defaultAddr.getDetail() : "");
            addressSnapshot = OrderPreviewResponse.AddressSnapshot.builder()
                    .addressId(defaultAddr.getId())
                    .contactName(defaultAddr.getContactName())
                    .contactPhone(defaultAddr.getPhone())
                    .fullAddress(fullAddress.trim())
                    .build();
        }

        return OrderPreviewResponse.builder()
                .shops(shopPreviews)
                .totalAmount(totalAmount)
                .deliveryFee(deliveryFee)
                .discountAmount(discountAmount)
                .payAmount(payAmount)
                .totalQuantity(selectedCarts.stream().mapToInt(CeCart::getQuantity).sum())
                .defaultAddress(addressSnapshot)
                .build();
    }

    // ==================== Order Creation ====================

    @Transactional
    public List<Long> createOrder(Long userId, OrderCreateRequest request) {
        LambdaQueryWrapper<CeCart> cartQuery = new LambdaQueryWrapper<CeCart>()
                .eq(CeCart::getUserId, userId)
                .orderByDesc(CeCart::getCreateTime);
        if (request.getCartItemIds() != null && !request.getCartItemIds().isEmpty()) {
            cartQuery.in(CeCart::getId, request.getCartItemIds());
        }
        List<CeCart> carts = cartService.list(cartQuery);
        List<CeCart> selectedCarts;
        if (request.getCartItemIds() != null && !request.getCartItemIds().isEmpty()) {
            selectedCarts = carts;
        } else {
            selectedCarts = carts.stream()
                    .filter(c -> Boolean.TRUE.equals(c.getSelected()))
                    .collect(Collectors.toList());
        }

        if (selectedCarts.isEmpty()) {
            throw new BusinessException("请先选择购物车商品");
        }

        CeAddress address = addressService.getOne(new LambdaQueryWrapper<CeAddress>()
                .eq(CeAddress::getId, request.getAddressId())
                .eq(CeAddress::getUserId, userId));
        if (address == null) {
            throw new BusinessException("收货地址不存在");
        }

        Map<Long, CeProduct> productMap = loadProductMap(selectedCarts);
        Map<Long, CeSku> skuMap = loadSkuMap(selectedCarts);
        Map<Long, CeShop> shopMap = loadShopMap(productMap.values());

        validateCartItems(selectedCarts, productMap, skuMap);
        Map<Long, BigDecimal> priceMap = resolvePrices(selectedCarts, productMap, skuMap);
        ensureRedisStockInitialized(selectedCarts, skuMap);

        // Deduct stock
        List<Long> deductedSkuIds = new ArrayList<>();
        List<Integer> deductedQuantities = new ArrayList<>();
        try {
            for (CeCart cart : selectedCarts) {
                Long skuId = resolveSkuId(cart, skuMap);
                if (skuId == null) continue; // 无SKU商品跳过库存扣减
                int qty = cart.getQuantity();
                stockService.deductStock(skuId, qty);
                deductedSkuIds.add(skuId);
                deductedQuantities.add(qty);
            }
        } catch (BusinessException e) {
            stockService.restoreStockBatch(deductedSkuIds, deductedQuantities);
            throw e;
        }

        try {
            Map<Long, List<CeCart>> cartsByShop = selectedCarts.stream()
                    .collect(Collectors.groupingBy(cart -> {
                        CeProduct p = productMap.get(cart.getProductId());
                        return p != null ? p.getShopId() : -1L;
                    }, LinkedHashMap::new, Collectors.toList()));

            List<OrderResponse> orderResponses = new ArrayList<>();

            CeBuilding building = buildingMapper.selectById(address.getBuildingId());
            CeCampus campus = (building != null) ? campusMapper.selectById(building.getCampusId()) : null;
            String fullAddress = (campus != null ? campus.getCampusName() : "") + " "
                    + (building != null ? building.getBuildingName() : "") + " "
                    + (address.getDetail() != null ? address.getDetail() : "");

            for (Map.Entry<Long, List<CeCart>> entry : cartsByShop.entrySet()) {
                CeShop shop = shopMap.get(entry.getKey());
                List<CeCart> shopCarts = entry.getValue();

                BigDecimal shopTotal = shopCarts.stream()
                        .map(c -> priceMap.getOrDefault(c.getId(), BigDecimal.ZERO)
                                .multiply(BigDecimal.valueOf(c.getQuantity())))
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal deliveryFee = (shop != null && shop.getDeliveryFee() != null) ? shop.getDeliveryFee() : BigDecimal.ZERO;
                // 优惠券折扣（只给第一个订单用）
                BigDecimal discountAmount = BigDecimal.ZERO;
                if (request.getCouponDiscount() != null && request.getCouponDiscount().compareTo(BigDecimal.ZERO) > 0 && orderResponses.isEmpty()) {
                    discountAmount = request.getCouponDiscount();
                }
                BigDecimal payAmount = shopTotal.add(deliveryFee).subtract(discountAmount);
                if (payAmount.compareTo(BigDecimal.ZERO) < 0) payAmount = BigDecimal.ZERO;

                String orderNo = generateOrderNo();

                CeOrder order = new CeOrder();
                order.setOrderNo(orderNo);
                order.setUserId(userId);
                order.setShopId(entry.getKey());
                order.setShopName(shop != null ? shop.getName() : "未知店铺");
                order.setShopLogo(shop != null ? shop.getLogo() : null);
                order.setAddressId(address.getId());
                order.setContactName(address.getContactName());
                order.setContactPhone(address.getPhone());
                order.setDeliveryAddress(fullAddress.trim());
                order.setTotalAmount(shopTotal);
                order.setDeliveryFee(deliveryFee);
                order.setDiscountAmount(discountAmount);
                order.setPayAmount(payAmount);
                order.setStatus(ORDER_STATUS_PENDING_PAY);
                order.setRemark(request.getRemark());
                order.setExpireTime(LocalDateTime.now().plusMinutes(ORDER_TIMEOUT_MINUTES));
                save(order);

                List<CeOrderItem> orderItems = new ArrayList<>();
                for (CeCart cart : shopCarts) {
                    CeProduct product = productMap.get(cart.getProductId());
                    CeSku sku = cart.getSkuId() != null ? skuMap.get(cart.getSkuId()) : null;
                    BigDecimal unitPrice = priceMap.get(cart.getId());
                    BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(cart.getQuantity()));

                    CeOrderItem item = new CeOrderItem();
                    item.setOrderId(order.getId());
                    item.setProductId(product.getId());
                    item.setProductName(product.getName());
                    item.setProductImage(product.getImage());
                    item.setSkuId(cart.getSkuId());
                    item.setSkuName(sku != null ? sku.getSpecValues() : null);
                    item.setSpecCombination(sku != null ? sku.getSpecValues() : null);
                    item.setQuantity(cart.getQuantity());
                    item.setUnitPrice(unitPrice);
                    item.setTotalPrice(totalPrice);
                    orderItemMapper.insert(item);
                    orderItems.add(item);
                }

                redisTemplate.opsForValue().set(
                        ORDER_EXPIRE_KEY_PREFIX + order.getId(),
                        orderNo,
                        ORDER_TIMEOUT_MINUTES,
                        TimeUnit.MINUTES);

                orderResponses.add(toOrderResponse(order, orderItems));
            }

            // Clear selected carts
            List<Long> cartIdsToDelete = selectedCarts.stream()
                    .filter(c -> productMap.get(c.getProductId()) != null)
                    .map(CeCart::getId)
                    .collect(Collectors.toList());
            if (!cartIdsToDelete.isEmpty()) {
                cartService.removeByIds(cartIdsToDelete);
            }

            // 核销优惠券
            if (request.getUserCouponId() != null) {
                try {
                    couponService.useCoupon(userId, request.getUserCouponId());
                } catch (Exception e) {
                    log.warn("优惠券核销失败: userCouponId={}", request.getUserCouponId(), e);
                }
            }

            return orderResponses.stream().map(OrderResponse::getId).collect(Collectors.toList());

        } catch (Exception e) {
            stockService.restoreStockBatch(deductedSkuIds, deductedQuantities);
            throw e;
        }
    }

    // ==================== Student Order Queries ====================

    @Transactional(readOnly = true)
    public OrderListResponse listStudentOrders(Long userId, String status, int page, int size) {
        LambdaQueryWrapper<CeOrder> wrapper = new LambdaQueryWrapper<CeOrder>()
                .eq(CeOrder::getUserId, userId)
                .orderByDesc(CeOrder::getCreateTime);
        if (status != null && !status.isEmpty()) {
            if (status.contains(",")) {
                wrapper.in(CeOrder::getStatus, (Object[]) status.split(","));
            } else {
                wrapper.eq(CeOrder::getStatus, status);
            }
        }
        return buildOrderListResponse(page, size, wrapper, 3);
    }

    @Transactional(readOnly = true)
    public OrderResponse getStudentOrderDetail(Long userId, Long orderId) {
        CeOrder order = getOne(new LambdaQueryWrapper<CeOrder>()
                .eq(CeOrder::getId, orderId)
                .eq(CeOrder::getUserId, userId));
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        List<CeOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<CeOrderItem>().eq(CeOrderItem::getOrderId, orderId));
        return toOrderResponse(order, items);
    }

    // ==================== Merchant Order Queries ====================

    @Transactional(readOnly = true)
    public OrderListResponse listMerchantOrders(Long merchantId, Long shopId, String status, int page, int size) {
        List<CeShop> shops = shopService.list(new LambdaQueryWrapper<CeShop>()
                .eq(CeShop::getUserId, merchantId)
                .orderByDesc(CeShop::getCreateTime));
        if (shops.isEmpty()) {
            throw new BusinessException("未找到关联店铺");
        }

        Long targetShopId = shopId;
        if (targetShopId == null) {
            targetShopId = shops.get(0).getId();
        }
        final Long finalShopId = targetShopId;
        boolean ownsShop = shops.stream().anyMatch(s -> s.getId().equals(finalShopId));
        if (!ownsShop) {
            throw new BusinessException("无权查看该店铺订单");
        }

        LambdaQueryWrapper<CeOrder> wrapper = new LambdaQueryWrapper<CeOrder>()
                .eq(CeOrder::getShopId, targetShopId)
                .orderByDesc(CeOrder::getCreateTime);
        if (status != null) {
            wrapper.eq(CeOrder::getStatus, status);
        }
        return buildOrderListResponse(page, size, wrapper, 3);
    }

    @Transactional(readOnly = true)
    public OrderResponse getMerchantOrderDetail(Long merchantId, Long orderId) {
        CeOrder order = getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        List<CeShop> shops = shopService.list(new LambdaQueryWrapper<CeShop>()
                .eq(CeShop::getUserId, merchantId));
        boolean ownsShop = shops.stream().anyMatch(s -> s.getId().equals(order.getShopId()));
        if (!ownsShop) {
            throw new BusinessException("无权查看该订单");
        }

        List<CeOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<CeOrderItem>().eq(CeOrderItem::getOrderId, orderId));
        return toOrderResponse(order, items);
    }

    // ==================== Admin Order Queries ====================

    @Transactional(readOnly = true)
    public OrderListResponse listAdminOrders(String status, Long shopId, String orderNo,
                                              LocalDateTime startTime, LocalDateTime endTime,
                                              int page, int size) {
        LambdaQueryWrapper<CeOrder> wrapper = new LambdaQueryWrapper<CeOrder>()
                .orderByDesc(CeOrder::getCreateTime);

        if (shopId != null) {
            wrapper.eq(CeOrder::getShopId, shopId);
        }
        if (status != null) {
            wrapper.eq(CeOrder::getStatus, status);
        }
        if (orderNo != null && !orderNo.isBlank()) {
            wrapper.like(CeOrder::getOrderNo, orderNo);
        }
        if (startTime != null) {
            wrapper.ge(CeOrder::getCreateTime, startTime);
        }
        if (endTime != null) {
            wrapper.le(CeOrder::getCreateTime, endTime);
        }

        return buildOrderListResponse(page, size, wrapper, 3);
    }

    @Transactional(readOnly = true)
    public OrderResponse getAdminOrderDetail(Long orderId) {
        CeOrder order = getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        List<CeOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<CeOrderItem>().eq(CeOrderItem::getOrderId, orderId));
        return toOrderResponse(order, items);
    }

    // ==================== Order Expiration ====================

    /**
     * 查找超时未支付的订单
     */
    @Transactional(readOnly = true)
    public List<CeOrder> findExpiredPendingOrders() {
        return list(new LambdaQueryWrapper<CeOrder>()
                .eq(CeOrder::getStatus, ORDER_STATUS_PENDING_PAY)
                .le(CeOrder::getExpireTime, LocalDateTime.now()));
    }

    /**
     * 取消超时订单并恢复库存
     */
    @Transactional
    public boolean cancelExpiredOrder(Long orderId) {
        CeOrder order = getById(orderId);
        if (order == null || !ORDER_STATUS_PENDING_PAY.equals(order.getStatus())) {
            return false;
        }
        order.setStatus("5"); // 已取消
        order.setCancelTime(LocalDateTime.now());
        updateById(order);

        // 恢复库存
        List<CeOrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<CeOrderItem>().eq(CeOrderItem::getOrderId, orderId));
        List<Long> skuIds = new ArrayList<>();
        List<Integer> quantities = new ArrayList<>();
        for (CeOrderItem item : items) {
            if (item.getSkuId() != null) {
                skuIds.add(item.getSkuId());
                quantities.add(item.getQuantity());
            }
        }
        if (!skuIds.isEmpty()) {
            stockService.restoreStockBatch(skuIds, quantities);
        }

        log.info("订单[{}]已自动取消", order.getOrderNo());
        return true;
    }

    // ==================== ICeOrderService ====================

    @Override
    public boolean confirmReceipt(Long orderId, Long userId) {
        CeOrder order = getById(orderId);
        if (order == null || !order.getUserId().equals(userId)) return false;
        if (!"3".equals(order.getStatus())) return false; // 仅配送中可确认
        order.setStatus("4");
        return updateById(order);
    }

    @Override
    public int autoCompleteDeliveredOrders() {
        // 自动完成已送达超时未确认的订单
        List<CeOrder> orders = list(new LambdaQueryWrapper<CeOrder>()
                .eq(CeOrder::getStatus, "3")
                .le(CeOrder::getUpdateTime, LocalDateTime.now().minusHours(24)));
        int count = 0;
        for (CeOrder order : orders) {
            order.setStatus("4");
            updateById(order);
            count++;
        }
        return count;
    }

    // ==================== Internal Helpers ====================

    private void validateCartItems(List<CeCart> carts, Map<Long, CeProduct> productMap, Map<Long, CeSku> skuMap) {
        for (CeCart cart : carts) {
            CeProduct product = productMap.get(cart.getProductId());
            if (product == null) {
                throw new BusinessException("商品不存在(ID:" + cart.getProductId() + ")");
            }
            if (product.getStatus() == null || product.getStatus() != PRODUCT_STATUS_ON_SALE) {
                throw new BusinessException("商品\"" + product.getName() + "\"已下架");
            }
            if (cart.getSkuId() != null) {
                CeSku sku = skuMap.get(cart.getSkuId());
                if (sku == null) {
                    throw new BusinessException("SKU不存在(ID:" + cart.getSkuId() + ")");
                }
                if (sku.getStatus() == null || sku.getStatus() != SKU_STATUS_ENABLED) {
                    throw new BusinessException("规格\"" + sku.getSpecValues() + "\"已禁用");
                }
            }
        }
    }

    private Map<Long, BigDecimal> resolvePrices(List<CeCart> carts, Map<Long, CeProduct> productMap,
                                                  Map<Long, CeSku> skuMap) {
        Map<Long, BigDecimal> priceMap = new HashMap<>();
        for (CeCart cart : carts) {
            if (cart.getSkuId() != null) {
                CeSku sku = skuMap.get(cart.getSkuId());
                priceMap.put(cart.getId(), sku.getPrice());
            } else {
                CeProduct product = productMap.get(cart.getProductId());
                priceMap.put(cart.getId(), product.getPrice());
            }
        }
        return priceMap;
    }

    private Long resolveSkuId(CeCart cart, Map<Long, CeSku> skuMap) {
        if (cart.getSkuId() != null) {
            return cart.getSkuId();
        }
        List<CeSku> skus = skuService.list(new LambdaQueryWrapper<CeSku>()
                .eq(CeSku::getProductId, cart.getProductId())
                .eq(CeSku::getStatus, SKU_STATUS_ENABLED));
        if (skus.size() == 1) {
            return skus.get(0).getId();
        }
        if (skus.isEmpty()) {
            return null; // 无SKU的商品，用商品价格
        }
        throw new BusinessException("商品\"" + cart.getProductId() + "\"存在多个规格，请选择规格");
    }

    private void ensureRedisStockInitialized(List<CeCart> carts, Map<Long, CeSku> skuMap) {
        for (CeCart cart : carts) {
            Long skuId = resolveSkuId(cart, skuMap);
            if (skuId == null) continue; // 无SKU商品跳过库存检查
            Integer redisStock = stockService.getStock(skuId);
            if (redisStock == null) {
                CeSku sku = skuMap.get(cart.getSkuId());
                if (sku != null) {
                    stockService.syncStockToRedis(skuId, sku.getStock());
                } else {
                    CeSku dbSku = skuService.getById(skuId);
                    if (dbSku != null) {
                        stockService.syncStockToRedis(skuId, dbSku.getStock());
                    }
                }
            }
        }
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(100000, 999999);
        return timestamp + random;
    }

    private OrderPreviewResponse.ItemPreview buildItemPreview(CeCart cart, CeProduct product,
                                                               Map<Long, CeSku> skuMap) {
        BigDecimal unitPrice;
        Boolean onSale = product.getStatus() != null && product.getStatus() == PRODUCT_STATUS_ON_SALE;
        Boolean stockAvailable = true;
        Boolean priceChanged = false;
        String skuName = null;
        String specCombination = null;

        if (cart.getSkuId() != null) {
            CeSku sku = skuMap.get(cart.getSkuId());
            if (sku != null) {
                unitPrice = sku.getPrice();
                skuName = sku.getSpecValues();
                specCombination = sku.getSpecValues();
                stockAvailable = sku.getStock() != null && sku.getStock() >= cart.getQuantity();
                if (sku.getStatus() == null || sku.getStatus() != SKU_STATUS_ENABLED) {
                    onSale = false;
                }
            } else {
                unitPrice = BigDecimal.ZERO;
            }
            priceChanged = cart.getAddedPrice() != null && unitPrice != null
                    && cart.getAddedPrice().compareTo(unitPrice) != 0;
        } else {
            unitPrice = product.getPrice();
            priceChanged = cart.getAddedPrice() != null
                    && cart.getAddedPrice().compareTo(product.getPrice()) != 0;
        }

        BigDecimal subtotal = unitPrice != null
                ? unitPrice.multiply(BigDecimal.valueOf(cart.getQuantity()))
                : BigDecimal.ZERO;

        return OrderPreviewResponse.ItemPreview.builder()
                .cartId(cart.getId())
                .productId(product.getId())
                .productName(product.getName())
                .productImage(product.getImage())
                .skuId(cart.getSkuId())
                .skuName(skuName)
                .specCombination(specCombination)
                .quantity(cart.getQuantity())
                .unitPrice(unitPrice)
                .subtotal(subtotal)
                .onSale(onSale)
                .stockAvailable(stockAvailable)
                .priceChanged(priceChanged)
                .build();
    }

    private Map<Long, CeProduct> loadProductMap(List<CeCart> carts) {
        Set<Long> productIds = carts.stream().map(CeCart::getProductId).collect(Collectors.toSet());
        return productService.listByIds(productIds).stream()
                .collect(Collectors.toMap(CeProduct::getId, p -> p));
    }

    private Map<Long, CeSku> loadSkuMap(List<CeCart> carts) {
        Set<Long> skuIds = carts.stream()
                .map(CeCart::getSkuId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        return skuIds.isEmpty() ? Map.of()
                : skuService.listByIds(skuIds).stream()
                        .collect(Collectors.toMap(CeSku::getId, s -> s));
    }

    private Map<Long, CeShop> loadShopMap(Collection<CeProduct> products) {
        Set<Long> shopIds = products.stream()
                .map(CeProduct::getShopId)
                .collect(Collectors.toSet());
        return shopIds.isEmpty() ? Map.of()
                : shopService.listByIds(shopIds).stream()
                        .collect(Collectors.toMap(CeShop::getId, s -> s));
    }

    private OrderResponse toOrderResponse(CeOrder order, List<CeOrderItem> items) {
        List<OrderResponse.OrderItemResponse> itemResponses = items.stream()
                .map(item -> OrderResponse.OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .productName(item.getProductName())
                        .productImage(item.getProductImage())
                        .skuId(item.getSkuId())
                        .skuName(item.getSkuName())
                        .specCombination(item.getSpecCombination())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(item.getTotalPrice())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .id(order.getId())
                .orderNo(order.getOrderNo())
                .userId(order.getUserId())
                .shopId(order.getShopId())
                .shopName(order.getShopName())
                .shopLogo(order.getShopLogo())
                .contactName(order.getContactName())
                .contactPhone(order.getContactPhone())
                .deliveryAddress(order.getDeliveryAddress())
                .totalAmount(order.getTotalAmount())
                .deliveryFee(order.getDeliveryFee())
                .discountAmount(order.getDiscountAmount())
                .payAmount(order.getPayAmount())
                .status(order.getStatus())
                .remark(order.getRemark())
                .payTime(order.getPayTime())
                .cancelTime(order.getCancelTime())
                .expireTime(order.getExpireTime())
                .createTime(order.getCreateTime())
                .items(itemResponses)
                .build();
    }

    private OrderListResponse buildOrderListResponse(int page, int size,
                                                      LambdaQueryWrapper<CeOrder> wrapper, int maxItems) {
        Page<CeOrder> orderPage = page(new Page<>(Math.max(page, 1), size), wrapper);
        List<CeOrder> orders = orderPage.getRecords();

        if (orders.isEmpty()) {
            return OrderListResponse.builder()
                    .records(List.of())
                    .total(orderPage.getTotal())
                    .page(page)
                    .size(size)
                    .pages(orderPage.getPages())
                    .build();
        }

        List<Long> orderIds = orders.stream().map(CeOrder::getId).collect(Collectors.toList());
        Map<Long, List<CeOrderItem>> itemsByOrderId = orderItemMapper.selectList(
                new LambdaQueryWrapper<CeOrderItem>().in(CeOrderItem::getOrderId, orderIds))
                .stream()
                .collect(Collectors.groupingBy(CeOrderItem::getOrderId));

        List<OrderListResponse.OrderSummary> summaries = orders.stream()
                .map(order -> {
                    List<CeOrderItem> allItems = itemsByOrderId.getOrDefault(order.getId(), Collections.emptyList());
                    List<OrderResponse.OrderItemResponse> itemResponses = allItems.stream()
                            .limit(maxItems)
                            .map(item -> OrderResponse.OrderItemResponse.builder()
                                    .id(item.getId())
                                    .productId(item.getProductId())
                                    .productName(item.getProductName())
                                    .productImage(item.getProductImage())
                                    .skuId(item.getSkuId())
                                    .skuName(item.getSkuName())
                                    .specCombination(item.getSpecCombination())
                                    .quantity(item.getQuantity())
                                    .unitPrice(item.getUnitPrice())
                                    .totalPrice(item.getTotalPrice())
                                    .build())
                            .collect(Collectors.toList());

                    return OrderListResponse.OrderSummary.builder()
                            .id(order.getId())
                            .orderNo(order.getOrderNo())
                            .userId(order.getUserId())
                            .contactName(order.getContactName())
                            .shopId(order.getShopId())
                            .shopName(order.getShopName())
                            .shopLogo(order.getShopLogo())
                            .totalAmount(order.getTotalAmount())
                            .deliveryFee(order.getDeliveryFee())
                            .payAmount(order.getPayAmount())
                            .status(order.getStatus())
                            .remark(order.getRemark())
                            .createTime(order.getCreateTime())
                            .items(itemResponses)
                            .build();
                })
                .collect(Collectors.toList());

        return OrderListResponse.builder()
                .records(summaries)
                .total(orderPage.getTotal())
                .page(page)
                .size(size)
                .pages(orderPage.getPages())
                .build();
    }
}
