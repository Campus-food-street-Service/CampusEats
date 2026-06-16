package com.campuseats.business.community.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.community.domain.CeGroupOrder;
import com.campuseats.business.community.domain.CeGroupOrderItem;
import com.campuseats.business.community.domain.CeGroupOrderMember;
import com.campuseats.business.common.dto.GroupOrderItemRequest;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.community.mapper.CeGroupOrderMapper;
import com.campuseats.business.community.mapper.CeGroupOrderItemMapper;
import com.campuseats.business.community.mapper.CeGroupOrderMemberMapper;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.domain.CeOrderItem;
import com.campuseats.business.order.mapper.CeOrderItemMapper;
import com.campuseats.business.order.service.CeOrderService;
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
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;

@Service
public class CeGroupOrderService extends ServiceImpl<CeGroupOrderMapper, CeGroupOrder> {

    @Autowired
    private CeGroupOrderMemberMapper memberMapper;

    @Autowired
    private CeGroupOrderItemMapper itemMapper;

    @Autowired
    private CeShopService ceShopService;

    @Autowired
    private CeProductService productService;

    @Autowired
    private CeSkuService skuService;

    @Autowired
    private CeOrderService orderService;

    @Autowired
    private CeOrderItemMapper orderItemMapper;

    @Transactional
    public CeGroupOrder create(CeGroupOrder order, Long userId, String userName) {
        if (order.getTargetCount() == null || order.getTargetCount() < 2) {
            order.setTargetCount(2);
        }
        if (order.getTargetCount() > 20) {
            order.setTargetCount(20);
        }
        if (order.getDeadlineTime() == null) {
            order.setDeadlineTime(LocalDateTime.now().plusHours(24));
        }
        order.setCreatorId(userId);
        order.setCreatorName(userName);
        order.setCurrentCount(1);
        order.setStatus("0");
        save(order);

        CeGroupOrderMember member = new CeGroupOrderMember();
        member.setGroupOrderId(order.getGroupOrderId());
        member.setUserId(userId);
        member.setUserName(userName);
        member.setIsCreator(1);
        memberMapper.insert(member);

        fillShopName(order);
        return order;
    }

    @Transactional
    public String join(Long groupOrderId, Long userId, String userName) {
        CeGroupOrder order = getById(groupOrderId);
        if (order == null) {
            return "拼单不存在";
        }

        expireIfNeeded(order);
        if (!"0".equals(order.getStatus())) {
            if ("1".equals(order.getStatus())) {
                return "拼单已完成";
            }
            if ("2".equals(order.getStatus())) {
                return "拼单已关闭";
            }
            return "拼单已过期";
        }

        if (order.getCurrentCount() >= order.getTargetCount()) {
            return "拼单已满员";
        }

        LambdaQueryWrapper<CeGroupOrderMember> qw = new LambdaQueryWrapper<>();
        qw.eq(CeGroupOrderMember::getGroupOrderId, groupOrderId);
        qw.eq(CeGroupOrderMember::getUserId, userId);
        if (memberMapper.selectCount(qw) > 0) {
            return "您已加入该拼单";
        }

        CeGroupOrderMember member = new CeGroupOrderMember();
        member.setGroupOrderId(groupOrderId);
        member.setUserId(userId);
        member.setUserName(userName);
        member.setIsCreator(0);
        memberMapper.insert(member);

        order.setCurrentCount(order.getCurrentCount() + 1);
        updateById(order);
        tryCompleteIfReady(order);

        return null;
    }

    @Transactional
    public void submitItems(Long groupOrderId, Long userId, String userName, List<GroupOrderItemRequest> requests) {
        CeGroupOrder order = getById(groupOrderId);
        if (order == null) {
            throw new BusinessException("拼单不存在");
        }
        expireIfNeeded(order);
        if (!"0".equals(order.getStatus())) {
            throw new BusinessException("拼单已结束，不能修改选菜");
        }
        ensureMember(order, userId, userName);
        if (requests == null || requests.isEmpty()) {
            throw new BusinessException("请选择菜品");
        }

        List<CeGroupOrderItem> nextItems = new ArrayList<>();
        for (GroupOrderItemRequest request : requests) {
            if (request.getProductId() == null) {
                throw new BusinessException("商品ID不能为空");
            }
            int quantity = request.getQuantity() == null ? 1 : request.getQuantity();
            if (quantity <= 0) {
                continue;
            }
            CeProduct product = productService.getById(request.getProductId());
            if (product == null || !Objects.equals(product.getShopId(), order.getShopId())) {
                throw new BusinessException("商品不属于当前拼单店铺");
            }
            if (product.getStatus() == null || product.getStatus() != 1) {
                throw new BusinessException("商品\"" + product.getName() + "\"已下架");
            }

            CeSku sku = null;
            BigDecimal unitPrice = product.getPrice() == null ? BigDecimal.ZERO : product.getPrice();
            if (request.getSkuId() != null) {
                sku = skuService.getById(request.getSkuId());
                if (sku == null || !Objects.equals(sku.getProductId(), product.getId())) {
                    throw new BusinessException("SKU不存在");
                }
                if (sku.getStatus() == null || sku.getStatus() != 1) {
                    throw new BusinessException("规格\"" + sku.getSpecValues() + "\"已禁用");
                }
                unitPrice = sku.getPrice() == null ? BigDecimal.ZERO : sku.getPrice();
            }

            CeGroupOrderItem item = new CeGroupOrderItem();
            item.setGroupOrderId(groupOrderId);
            item.setUserId(userId);
            item.setUserName(userName);
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setProductImage(product.getImage());
            item.setSkuId(request.getSkuId());
            item.setSkuName(sku != null ? sku.getSpecValues() : null);
            item.setSpecCombination(sku != null ? sku.getSpecValues() : null);
            item.setQuantity(quantity);
            item.setUnitPrice(unitPrice);
            item.setTotalPrice(unitPrice.multiply(BigDecimal.valueOf(quantity)));
            nextItems.add(item);
        }
        if (nextItems.isEmpty()) {
            throw new BusinessException("请选择菜品");
        }

        itemMapper.delete(new LambdaQueryWrapper<CeGroupOrderItem>()
                .eq(CeGroupOrderItem::getGroupOrderId, groupOrderId)
                .eq(CeGroupOrderItem::getUserId, userId)
                .isNull(CeGroupOrderItem::getOrderId));
        nextItems.forEach(itemMapper::insert);
        tryCompleteIfReady(order);
    }

    @Transactional
    public void close(Long groupOrderId) {
        LambdaUpdateWrapper<CeGroupOrder> uw = new LambdaUpdateWrapper<>();
        uw.eq(CeGroupOrder::getGroupOrderId, groupOrderId);
        uw.set(CeGroupOrder::getStatus, "2");
        update(uw);
    }

    public void expireIfNeeded(CeGroupOrder order) {
        if ("0".equals(order.getStatus()) && order.getDeadlineTime() != null
                && order.getDeadlineTime().isBefore(LocalDateTime.now())) {
            order.setStatus("2");
            LambdaUpdateWrapper<CeGroupOrder> uw = new LambdaUpdateWrapper<>();
            uw.eq(CeGroupOrder::getGroupOrderId, order.getGroupOrderId());
            uw.set(CeGroupOrder::getStatus, "2");
            update(uw);
        }
    }

    public int expireAll() {
        LambdaQueryWrapper<CeGroupOrder> qw = new LambdaQueryWrapper<>();
        qw.eq(CeGroupOrder::getStatus, "0");
        qw.lt(CeGroupOrder::getDeadlineTime, LocalDateTime.now());
        List<CeGroupOrder> expiredList = list(qw);
        if (expiredList.isEmpty()) {
            return 0;
        }
        List<Long> ids = expiredList.stream().map(CeGroupOrder::getGroupOrderId).collect(Collectors.toList());
        LambdaUpdateWrapper<CeGroupOrder> uw = new LambdaUpdateWrapper<>();
        uw.in(CeGroupOrder::getGroupOrderId, ids);
        uw.set(CeGroupOrder::getStatus, "2");
        return baseMapper.update(null, uw);
    }

    public List<CeGroupOrderMember> getMembers(Long groupOrderId) {
        LambdaQueryWrapper<CeGroupOrderMember> qw = new LambdaQueryWrapper<>();
        qw.eq(CeGroupOrderMember::getGroupOrderId, groupOrderId);
        qw.orderByAsc(CeGroupOrderMember::getJoinTime);
        List<CeGroupOrderMember> members = memberMapper.selectList(qw);
        attachMemberItems(groupOrderId, members);
        return members;
    }

    public CeGroupOrder getDetail(Long groupOrderId, Long userId) {
        CeGroupOrder order = getById(groupOrderId);
        if (order == null) {
            return null;
        }
        expireIfNeeded(order);
        fillShopName(order);
        order.setCurrentUserId(userId);
        order.setMembers(getMembers(groupOrderId));
        return order;
    }

    public void fillShopName(CeGroupOrder order) {
        if (order.getShopId() != null) {
            CeShop shop = ceShopService.getById(order.getShopId());
            if (shop != null) {
                order.setShopName(shop.getName());
            }
        }
    }

    private void ensureMember(CeGroupOrder order, Long userId, String userName) {
        LambdaQueryWrapper<CeGroupOrderMember> qw = new LambdaQueryWrapper<>();
        qw.eq(CeGroupOrderMember::getGroupOrderId, order.getGroupOrderId());
        qw.eq(CeGroupOrderMember::getUserId, userId);
        if (memberMapper.selectCount(qw) > 0) {
            return;
        }
        String errorMsg = join(order.getGroupOrderId(), userId, userName);
        if (errorMsg != null && !errorMsg.contains("已加入")) {
            throw new BusinessException(errorMsg);
        }
    }

    private void attachMemberItems(Long groupOrderId, List<CeGroupOrderMember> members) {
        if (members.isEmpty()) {
            return;
        }
        List<CeGroupOrderItem> items = itemMapper.selectList(new LambdaQueryWrapper<CeGroupOrderItem>()
                .eq(CeGroupOrderItem::getGroupOrderId, groupOrderId)
                .orderByAsc(CeGroupOrderItem::getCreateTime));
        Map<Long, List<CeGroupOrderItem>> itemsByUser = items.stream()
                .collect(Collectors.groupingBy(CeGroupOrderItem::getUserId));
        for (CeGroupOrderMember member : members) {
            List<CeGroupOrderItem> userItems = itemsByUser.getOrDefault(member.getUserId(), Collections.emptyList());
            member.setItems(userItems);
            BigDecimal itemAmount = userItems.stream()
                    .map(CeGroupOrderItem::getTotalPrice)
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            member.setItemAmount(itemAmount);
            userItems.stream().map(CeGroupOrderItem::getOrderId).filter(Objects::nonNull).findFirst().ifPresent(orderId -> {
                member.setOrderId(orderId);
                CeOrder order = orderService.getById(orderId);
                if (order != null) {
                    member.setDeliveryFeeShare(order.getDeliveryFee());
                    member.setPayAmount(order.getPayAmount());
                }
            });
        }
    }

    private void tryCompleteIfReady(CeGroupOrder order) {
        CeGroupOrder latest = getById(order.getGroupOrderId());
        if (latest == null || !"0".equals(latest.getStatus())) {
            return;
        }
        if (latest.getCurrentCount() == null || latest.getTargetCount() == null
                || latest.getCurrentCount() < latest.getTargetCount()) {
            return;
        }

        List<CeGroupOrderMember> members = getMembers(latest.getGroupOrderId());
        if (members.isEmpty() || members.stream().anyMatch(member -> member.getItems() == null || member.getItems().isEmpty())) {
            return;
        }

        CeShop shop = ceShopService.getById(latest.getShopId());
        BigDecimal deliveryFee = shop != null && shop.getDeliveryFee() != null ? shop.getDeliveryFee() : BigDecimal.ZERO;
        BigDecimal share = deliveryFee.divide(BigDecimal.valueOf(members.size()), 2, RoundingMode.HALF_UP);
        BigDecimal allocated = BigDecimal.ZERO;
        List<Long> orderIds = new ArrayList<>();

        for (int i = 0; i < members.size(); i++) {
            CeGroupOrderMember member = members.get(i);
            BigDecimal deliveryShare = i == members.size() - 1 ? deliveryFee.subtract(allocated) : share;
            allocated = allocated.add(deliveryShare);
            Long orderId = createMemberOrder(latest, shop, member, deliveryShare);
            orderIds.add(orderId);
        }

        latest.setStatus("1");
        latest.setOrderIds(orderIds.stream().map(String::valueOf).collect(Collectors.joining(",")));
        updateById(latest);
    }

    private Long createMemberOrder(CeGroupOrder groupOrder, CeShop shop, CeGroupOrderMember member, BigDecimal deliveryShare) {
        BigDecimal itemAmount = member.getItems().stream()
                .map(CeGroupOrderItem::getTotalPrice)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        CeOrder order = new CeOrder();
        order.setOrderNo(generateOrderNo());
        order.setUserId(member.getUserId());
        order.setShopId(groupOrder.getShopId());
        order.setShopName(shop != null ? shop.getName() : groupOrder.getShopName());
        order.setShopLogo(shop != null ? shop.getLogo() : null);
        order.setContactName(member.getUserName());
        order.setDeliveryAddress(groupOrder.getDestination());
        order.setTotalAmount(itemAmount);
        order.setDeliveryFee(deliveryShare);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setPayAmount(itemAmount.add(deliveryShare));
        order.setStatus("0");
        order.setRemark("拼单#" + groupOrder.getGroupOrderId() + " " + (groupOrder.getTitle() == null ? "" : groupOrder.getTitle()));
        order.setExpireTime(LocalDateTime.now().plusMinutes(30));
        orderService.save(order);

        for (CeGroupOrderItem groupItem : member.getItems()) {
            CeOrderItem item = new CeOrderItem();
            item.setOrderId(order.getId());
            item.setProductId(groupItem.getProductId());
            item.setProductName(groupItem.getProductName());
            item.setProductImage(groupItem.getProductImage());
            item.setSkuId(groupItem.getSkuId());
            item.setSkuName(groupItem.getSkuName());
            item.setSpecCombination(groupItem.getSpecCombination());
            item.setQuantity(groupItem.getQuantity());
            item.setUnitPrice(groupItem.getUnitPrice());
            item.setTotalPrice(groupItem.getTotalPrice());
            orderItemMapper.insert(item);
            groupItem.setOrderId(order.getId());
            itemMapper.updateById(groupItem);
        }

        member.setDeliveryFeeShare(deliveryShare);
        member.setPayAmount(itemAmount.add(deliveryShare));
        member.setOrderId(order.getId());
        return order.getId();
    }

    private String generateOrderNo() {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        int random = ThreadLocalRandom.current().nextInt(100000, 999999);
        return timestamp + random;
    }
}
