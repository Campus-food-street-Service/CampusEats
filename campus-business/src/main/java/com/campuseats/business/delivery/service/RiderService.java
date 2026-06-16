package com.campuseats.business.delivery.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campuseats.business.delivery.domain.CeDeliveryRider;
import com.campuseats.business.delivery.mapper.CeDeliveryRiderMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RiderService extends ServiceImpl<CeDeliveryRiderMapper, CeDeliveryRider> {

    /**
     * 查找当前可接单的骑手(在线且未满载)
     */
    public List<CeDeliveryRider> getAvailableRiders() {
        return baseMapper.selectAvailableRiders();
    }

    /**
     * 增加骑手负载
     */
    public void incrementLoad(Long riderId) {
        baseMapper.incrementLoad(riderId);
    }

    /**
     * 减少骑手负载
     */
    public void decrementLoad(Long riderId) {
        baseMapper.decrementLoad(riderId);
    }

    /**
     * 获取指定校区在线的骑手
     */
    public List<CeDeliveryRider> getOnlineRidersByCampus(Long campusId) {
        LambdaQueryWrapper<CeDeliveryRider> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CeDeliveryRider::getStatus, "ONLINE")
               .apply("current_load < max_load");
        if (campusId != null) {
            wrapper.eq(CeDeliveryRider::getCampusId, campusId);
        }
        return list(wrapper);
    }
}
