package com.campuseats.business.chat.ws;

import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.campuseats.business.chat.domain.CeChatMessage;
import com.campuseats.business.chat.mapper.CeChatMessageMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;

@Component
public class ChatWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(ChatWebSocketHandler.class);

    @Autowired
    private CeChatMessageMapper chatMessageMapper;

    private final Map<Long, Set<WebSocketSession>> sessionsByOrder = new ConcurrentHashMap<>();
    private final Map<String, Long> orderBySessionId = new ConcurrentHashMap<>();
    private final Map<String, Long> senderIdBySessionId = new ConcurrentHashMap<>();
    private final Map<String, String> senderTypeBySessionId = new ConcurrentHashMap<>();
    private final Map<String, String> senderNameBySessionId = new ConcurrentHashMap<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        Long orderId = getAttrLong(session, "orderId");
        Long senderId = getAttrLong(session, "senderId");
        String senderType = getAttrStr(session, "senderType");
        String senderName = getAttrStr(session, "senderName");

        if (orderId == null || senderId == null || senderType == null) {
            log.warn("Chat WebSocket 连接缺少必要参数，关闭: {}", session.getId());
            try { session.close(); } catch (IOException ignored) {}
            return;
        }

        sessionsByOrder.computeIfAbsent(orderId, k -> new CopyOnWriteArraySet<>()).add(session);
        orderBySessionId.put(session.getId(), orderId);
        senderIdBySessionId.put(session.getId(), senderId);
        senderTypeBySessionId.put(session.getId(), senderType);
        senderNameBySessionId.put(session.getId(), senderName);

        log.info("Chat WebSocket 连接已建立: orderId={}, senderId={}, senderType={}, sessionId={}",
                orderId, senderId, senderType, session.getId());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        Long orderId = orderBySessionId.remove(session.getId());
        senderIdBySessionId.remove(session.getId());
        senderTypeBySessionId.remove(session.getId());
        senderNameBySessionId.remove(session.getId());

        if (orderId != null) {
            Set<WebSocketSession> sessions = sessionsByOrder.get(orderId);
            if (sessions != null) {
                sessions.remove(session);
                if (sessions.isEmpty()) {
                    sessionsByOrder.remove(orderId);
                }
            }
            log.info("Chat WebSocket 断开: orderId={}, sessionId={}, reason={}", orderId, session.getId(), status);
        }
    }

    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) {
        Long orderId = orderBySessionId.get(session.getId());
        Long senderId = senderIdBySessionId.get(session.getId());
        String senderType = senderTypeBySessionId.get(session.getId());
        String senderName = senderNameBySessionId.get(session.getId());

        if (orderId == null || senderId == null) {
            log.warn("收到未认证会话的消息: sessionId={}", session.getId());
            return;
        }

        String payload = message.getPayload();
        String content;
        try {
            JSONObject json = JSON.parseObject(payload);
            content = json.getString("content");
        } catch (Exception e) {
            log.warn("消息解析失败: payload={}", payload);
            return;
        }

        if (content == null || content.trim().isEmpty()) {
            return;
        }

        CeChatMessage chatMessage = new CeChatMessage();
        chatMessage.setOrderId(orderId);
        chatMessage.setSenderId(senderId);
        chatMessage.setSenderType(senderType);
        chatMessage.setSenderName(senderName);
        chatMessage.setContent(content.trim());
        chatMessage.setCreateTime(LocalDateTime.now());

        chatMessageMapper.insert(chatMessage);

        broadcast(orderId, chatMessage);
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) {
        log.error("Chat WebSocket 传输错误: sessionId={}, error={}", session.getId(), exception.getMessage());
        try { session.close(); } catch (IOException ignored) {}
    }

    public void broadcast(Long orderId, CeChatMessage message) {
        Set<WebSocketSession> sessions = sessionsByOrder.get(orderId);
        if (sessions == null || sessions.isEmpty()) {
            return;
        }

        JSONObject payload = new JSONObject();
        payload.put("type", "chat");
        payload.put("messageId", message.getId());
        payload.put("orderId", message.getOrderId());
        payload.put("senderId", message.getSenderId());
        payload.put("senderType", message.getSenderType());
        payload.put("senderName", message.getSenderName());
        payload.put("content", message.getContent());
        payload.put("createTime", message.getCreateTime() != null ? message.getCreateTime().toString() : null);

        String json = payload.toJSONString();
        TextMessage textMessage = new TextMessage(json);

        for (WebSocketSession session : sessions) {
            if (session.isOpen()) {
                try {
                    session.sendMessage(textMessage);
                } catch (IOException e) {
                    log.error("发送 Chat WebSocket 消息失败: orderId={}, sessionId={}, error={}",
                            orderId, session.getId(), e.getMessage());
                }
            }
        }
    }

    public void broadcastViaRest(Long orderId, Long senderId, String senderType, String senderName, String content) {
        CeChatMessage chatMessage = new CeChatMessage();
        chatMessage.setOrderId(orderId);
        chatMessage.setSenderId(senderId);
        chatMessage.setSenderType(senderType);
        chatMessage.setSenderName(senderName);
        chatMessage.setContent(content);
        chatMessage.setCreateTime(LocalDateTime.now());

        chatMessageMapper.insert(chatMessage);
        broadcast(orderId, chatMessage);
    }

    public boolean hasActiveConnections(Long orderId) {
        Set<WebSocketSession> sessions = sessionsByOrder.get(orderId);
        return sessions != null && !sessions.isEmpty();
    }

    private Long getAttrLong(WebSocketSession session, String key) {
        Object attr = session.getAttributes().get(key);
        if (attr == null) return null;
        if (attr instanceof Long) return (Long) attr;
        try {
            return Long.parseLong(attr.toString());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private String getAttrStr(WebSocketSession session, String key) {
        Object attr = session.getAttributes().get(key);
        return attr != null ? attr.toString() : null;
    }
}
