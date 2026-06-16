package com.campuseats.business.delivery.service;

import com.campuseats.business.delivery.domain.CeDeliveryTask;

public interface DeliveryTrackBroadcaster {

    void broadcast(CeDeliveryTask task);
}
