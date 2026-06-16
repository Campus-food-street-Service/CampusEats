package com.campuseats.business.notification.ws;

import com.alibaba.fastjson2.JSON;
import com.campuseats.business.notification.domain.CeNotification;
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

@Component
public class NotificationWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(NotificationWebSocketHandler.class);

    private final Map<Long, Set<WebSocketSession>> sessionsByUser = new ConcurrentHashMap<>();
    private final Map<String, Long> userBySessionId = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long userId = getUserIdFromSession(session);
        if (userId == null) {
            log.warn("WebSocket连接无userId，关闭: {}", session.getId());
            try { session.close(); } catch (IOException ignored) {}
            return;
        }

        sessionsByUser.computeIfAbsent(userId, k -> new CopyOnWriteArraySet<>()).add(session);
        userBySessionId.put(session.getId(), userId);
        log.info("通知WebSocket连接: userId={}, sessionId={}", userId, session.getId());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long userId = userBySessionId.remove(session.getId());
        if (userId != null) {
            Set<WebSocketSession> sessions = sessionsByUser.get(userId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    sessionsByUser.remove(userId);
                }
            }
            log.info("通知WebSocket断开: userId={}, sessionId={}", userId, session.getId());
        }
    }

    public void pushToUser(Long userId, CeNotification notification) {
        Set<WebSocketSession> sessions = sessionsByUser.get(userId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        String message = JSON.toJSONString(notification);
        TextMessage textMessage = new TextMessage(message);

        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException e) {
                    log.error("推送通知失败: userId={}, sessionId={}", userId, session.getId(), e);
                }
            }
        }
    }

    private Long getUserIdFromSession(WebSocketSession session) {
        Object attr = session.getAttributes().get("userId");
        if (attr instanceof Long) {
            return (Long) attr;
        }
        if (attr instanceof String) {
            return Long.valueOf((String) attr);
        }
        return null;
    }
}
