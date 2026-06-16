package com.campuseats.business.review.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.common.dto.ReviewResponse;
import com.campuseats.business.common.enums.OrderStatusEnum;
import com.campuseats.business.common.exception.BusinessException;
import com.campuseats.business.order.domain.CeOrder;
import com.campuseats.business.order.service.CeOrderService;
import com.campuseats.business.review.domain.CeReview;
import com.campuseats.business.review.mapper.CeReviewMapper;
import com.campuseats.business.shop.domain.CeShop;
import com.campuseats.business.shop.service.CeShopService;
import com.campuseats.business.user.domain.CeUser;
import com.campuseats.business.user.mapper.CeUserMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CeReviewService extends ServiceImpl<CeReviewMapper, CeReview> {

    private static final int MAX_IMAGES = 9;
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    private CeOrderService orderService;

    @Autowired
    private CeShopService shopService;

    @Autowired
    private CeUserMapper userMapper;

    @Transactional(rollbackFor = Exception.class)
    public ReviewResponse submitReview(Long userId, Long orderId, Integer rating, String content, String images) {
        if (rating == null || rating < 1 || rating > 5) {
            throw new BusinessException("评分必须在1-5之间");
        }

        validateImages(images);

        CeOrder order = orderService.getOne(new LambdaQueryWrapper<CeOrder>()
                .eq(CeOrder::getId, orderId)
                .eq(CeOrder::getUserId, userId));
        if (order == null) {
            throw new BusinessException("订单不存在");
        }

        if (!OrderStatusEnum.COMPLETED.getCode().equals(order.getStatus())) {
            throw new BusinessException("只能评价已完成的订单");
        }

        CeReview existing = getOne(new LambdaQueryWrapper<CeReview>()
                .eq(CeReview::getOrderId, orderId));
        if (existing != null) {
            throw new BusinessException("该订单已评价");
        }

        CeReview review = new CeReview();
        review.setOrderId(orderId);
        review.setUserId(userId);
        review.setShopId(order.getShopId());
        review.setRating(rating);
        review.setContent(content);
        review.setImages(images);
        review.setCreateTime(LocalDateTime.now());
        save(review);

        updateShopRating(order.getShopId(), rating);

        return toReviewResponse(review);
    }

    public ReviewResponse getOrderReview(Long userId, Long orderId) {
        CeReview review = getOne(new LambdaQueryWrapper<CeReview>()
                .eq(CeReview::getOrderId, orderId)
                .eq(CeReview::getUserId, userId));
        if (review == null) {
            return null;
        }
        return toReviewResponse(review);
    }

    public Page<ReviewResponse> listShopReviews(Long shopId, int page, int size) {
        Page<CeReview> reviewPage = page(new Page<>(Math.max(page, 1), size),
                new LambdaQueryWrapper<CeReview>()
                        .eq(CeReview::getShopId, shopId)
                        .orderByDesc(CeReview::getCreateTime));

        List<ReviewResponse> responses = enrichReviewResponses(reviewPage.getRecords());

        Page<ReviewResponse> result = new Page<>(reviewPage.getCurrent(), reviewPage.getSize(), reviewPage.getTotal());
        result.setRecords(responses);
        return result;
    }

    public Page<ReviewResponse> listUserReviews(Long userId, int page, int size) {
        Page<CeReview> reviewPage = page(new Page<>(Math.max(page, 1), size),
                new LambdaQueryWrapper<CeReview>()
                        .eq(CeReview::getUserId, userId)
                        .orderByDesc(CeReview::getCreateTime));

        List<ReviewResponse> responses = enrichReviewResponses(reviewPage.getRecords());

        Page<ReviewResponse> result = new Page<>(reviewPage.getCurrent(), reviewPage.getSize(), reviewPage.getTotal());
        result.setRecords(responses);
        return result;
    }

    private void validateImages(String images) {
        if (images == null || images.isEmpty()) {
            return;
        }
        try {
            List<String> imageList = objectMapper.readValue(images, new TypeReference<List<String>>() {});
            if (imageList.size() > MAX_IMAGES) {
                throw new BusinessException("评价图片最多" + MAX_IMAGES + "张");
            }
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            throw new BusinessException("图片格式不正确");
        }
    }

    private void updateShopRating(Long shopId, int newRating) {
        CeShop shop = shopService.getById(shopId);
        if (shop == null) {
            return;
        }

        int currentCount = shop.getReviewCount() != null ? shop.getReviewCount() : 0;
        BigDecimal currentAvg = shop.getAvgRating() != null ? shop.getAvgRating() : BigDecimal.ZERO;

        int newCount = currentCount + 1;
        BigDecimal newAvg = currentAvg.multiply(BigDecimal.valueOf(currentCount))
                .add(BigDecimal.valueOf(newRating))
                .divide(BigDecimal.valueOf(newCount), 2, RoundingMode.HALF_UP);

        shop.setAvgRating(newAvg);
        shop.setReviewCount(newCount);
        shopService.updateById(shop);
    }

    private List<ReviewResponse> enrichReviewResponses(List<CeReview> reviews) {
        if (reviews.isEmpty()) {
            return List.of();
        }

        Set<Long> userIds = reviews.stream().map(CeReview::getUserId).collect(Collectors.toSet());
        Map<Long, CeUser> userMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(CeUser::getId, u -> u));

        return reviews.stream()
                .map(r -> toReviewResponse(r, userMap.get(r.getUserId())))
                .collect(Collectors.toList());
    }

    private ReviewResponse toReviewResponse(CeReview review) {
        CeUser user = userMapper.selectById(review.getUserId());
        return toReviewResponse(review, user);
    }

    private ReviewResponse toReviewResponse(CeReview review, CeUser user) {
        return ReviewResponse.builder()
                .id(review.getId())
                .orderId(review.getOrderId())
                .userId(review.getUserId())
                .shopId(review.getShopId())
                .rating(review.getRating())
                .content(review.getContent())
                .images(review.getImages())
                .createTime(review.getCreateTime())
                .nickname(user != null ? user.getNickName() : null)
                .avatar(user != null ? user.getAvatar() : null)
                .build();
    }
}
