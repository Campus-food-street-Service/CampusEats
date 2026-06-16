package com.campuseats.business.delivery.service;

import com.campuseats.business.delivery.domain.CeDeliveryTask;
import com.campuseats.business.delivery.ws.DeliveryWebSocketHandler;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * WebSocket配送追踪广播器实现
 */
@Service
public class WebSocketDeliveryTrackBroadcaster implements DeliveryTrackBroadcaster {

    private final DeliveryWebSocketHandler webSocketHandler;

    public WebSocketDeliveryTrackBroadcaster(DeliveryWebSocketHandler webSocketHandler) {
        this.webSocketHandler = webSocketHandler;
    }

    @Override
    public void broadcast(CeDeliveryTask task) {
        if (task == null) {
            return;
        }
        Map<String, Object> payload = new HashMap<>();
        payload.put("type", "status");
        payload.put("taskId", task.getId());
        payload.put("orderId", task.getOrderId());
        payload.put("status", mapStatus(task.getStatus()));
        payload.put("riderId", task.getRiderId());
        webSocketHandler.broadcast(task.getOrderId(), com.alibaba.fastjson2.JSON.toJSONString(payload));
    }

    private String mapStatus(String dbStatus) {
        if (dbStatus == null) return "pending";
        switch (dbStatus) {
            case "PENDING": return "pending";
            case "ASSIGNED": return "accepted";
            case "PICKING": return "picked_up";
            case "DELIVERING": return "delivering";
            case "COMPLETED": return "completed";
            default: return "pending";
        }
    }
}
