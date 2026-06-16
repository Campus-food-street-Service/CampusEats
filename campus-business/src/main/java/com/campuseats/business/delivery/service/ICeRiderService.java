package com.campuseats.business.delivery.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campuseats.business.rider.domain.CeRider;

public interface ICeRiderService extends IService<CeRider> {

    CeRider findAvailableRider();

    void markBusy(Long riderId);

    void release(Long riderId);
}
