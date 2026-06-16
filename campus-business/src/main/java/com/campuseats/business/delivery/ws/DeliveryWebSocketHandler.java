package com.campuseats.business.delivery.ws;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * 配送追踪 WebSocket 处理器
 * <p>管理每个orderId的WebSocket连接，支持广播位置更新</p>
 */
@Component
public class DeliveryWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(DeliveryWebSocketHandler.class);

    /** orderId → 已连接的WebSocket会话集合 */
    private final Map<Long, Set<WebSocketSession>> sessionsByOrder = new ConcurrentHashMap<>();

    /** sessionId → orderId 映射（用于关闭时清除） */
    private final Map<String, Long> orderBySessionId = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long orderId = getOrderIdFromSession(session);
        if (orderId == null) {
            log.warn("WebSocket连接无orderId，关闭: {}", session.getId());
            try { session.close(); } catch (IOException ignored) {}
            return;
        }

        sessionsByOrder.computeIfAbsent(orderId, k -> new CopyOnWriteArraySet<>()).add(session);
        orderBySessionId.put(session.getId(), orderId);
        log.info("WebSocket客户端连接: orderId={}, sessionId={}, 当前连接数={}",
                orderId, session.getId(), sessionsByOrder.get(orderId).size());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long orderId = orderBySessionId.remove(session.getId());
        if (orderId != null) {
            Set<WebSocketSession> sessions = sessionsByOrder.get(orderId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    sessionsByOrder.remove(orderId);
                }
            }
            log.info("WebSocket客户端断开: orderId={}, sessionId={}, reason={}", orderId, session.getId(), status);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        // 客户端消息（保留扩展点）
        log.debug("收到客户端消息: sessionId={}, payload={}", session.getId(), message.getPayload());
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("WebSocket传输错误: sessionId={}, error={}", session.getId(), exception.getMessage());
        try { session.close(); } catch (IOException ignored) {}
    }

    /**
     * 向指定orderId的所有连接客户端广播消息
     *
     * @param orderId  订单ID
     * @param message  JSON格式消息
     */
    public void broadcast(Long orderId, String message) {
        Set<WebSocketSession> sessions = sessionsByOrder.get(orderId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        TextMessage textMessage = new TextMessage(message);
        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException e) {
                    log.error("发送WebSocket消息失败: orderId={}, sessionId={}, error={}",
                            orderId, session.getId(), e.getMessage());
                }
            }
        }
    }

    /**
     * 检查指定orderId是否有活跃的WebSocket连接
     */
    public boolean hasActiveConnections(Long orderId) {
        Set<WebSocketSession> sessions = sessionsByOrder.get(orderId);
        return sessions != null && !sessions.isEmpty();
    }

    private Long getOrderIdFromSession(WebSocketSession session) {
        Object attr = session.getAttributes().get("orderId");
        if (attr == null) return null;
        if (attr instanceof Long) return (Long) attr;
        try {
            return Long.parseLong(attr.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
