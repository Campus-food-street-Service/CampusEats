package com.campuseats.business.config;

import com.campuseats.business.chat.ws.ChatWebSocketHandler;
import com.campuseats.business.delivery.ws.DeliveryWebSocketHandler;
import com.campuseats.business.notification.ws.NotificationWebSocketHandler;
import com.ruoyi.common.constant.CacheConstants;
import com.ruoyi.common.core.domain.model.LoginUser;
import com.ruoyi.common.core.redis.RedisCache;
import com.ruoyi.common.utils.StringUtils;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;
import org.springframework.web.socket.server.HandshakeInterceptor;

import java.util.Map;

/**
 * WebSocket配置
 * <p>配送追踪 /ws/delivery/{orderId}?token=xxx</p>
 */
@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private static final Logger log = LoggerFactory.getLogger(WebSocketConfig.class);

    @Autowired
    private DeliveryWebSocketHandler deliveryWebSocketHandler;

    @Autowired
    private NotificationWebSocketHandler notificationWebSocketHandler;

    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    @Autowired
    private RedisCache redisCache;

    /**
     * JWT secret，从RuoYi读取Nacos配置注入
     */
    @org.springframework.beans.factory.annotation.Value("${token.secret}")
    private String tokenSecret;

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(deliveryWebSocketHandler, "/ws/delivery/{orderId}")
                .addInterceptors(handshakeInterceptor())
                .setAllowedOrigins("*");

        registry.addHandler(notificationWebSocketHandler, "/ws/notification/{userId}")
                .addInterceptors(notificationHandshakeInterceptor())
                .setAllowedOrigins("*");

        registry.addHandler(chatWebSocketHandler, "/ws/chat/{orderId}")
                .addInterceptors(chatHandshakeInterceptor())
                .setAllowedOrigins("*");
    }

    private HandshakeInterceptor notificationHandshakeInterceptor() {
        return new HandshakeInterceptor() {
            @Override
            public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                            WebSocketHandler wsHandler, Map<String, Object> attributes) {
                String path = request.getURI().getPath();
                String userId = extractPathSegment(path, "notification");
                if (StringUtils.isEmpty(userId)) {
                    log.warn("通知WebSocket握手失败: 缺少userId");
                    return false;
                }

                String query = request.getURI().getQuery();
                String token = getQueryParam(query, "token");
                if (StringUtils.isEmpty(token)) {
                    log.warn("通知WebSocket握手失败: 缺少token, userId={}", userId);
                    return false;
                }

                LoginUser loginUser = validateToken(token);
                if (loginUser == null) {
                    log.warn("通知WebSocket握手失败: token无效, userId={}", userId);
                    return false;
                }

                attributes.put("userId", userId);
                attributes.put("loginUser", loginUser);
                log.info("通知WebSocket连接建立: userId={}, user={}", userId, loginUser.getUsername());
                return true;
            }

            @Override
            public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                        WebSocketHandler wsHandler, Exception exception) {
            }
        };
    }

    private HandshakeInterceptor chatHandshakeInterceptor() {
        return new HandshakeInterceptor() {
            @Override
            public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                            WebSocketHandler wsHandler, Map<String, Object> attributes) {
                String path = request.getURI().getPath();
                String orderId = extractPathSegment(path, "chat");
                if (StringUtils.isEmpty(orderId)) {
                    log.warn("Chat WebSocket 握手失败: 缺少orderId");
                    return false;
                }

                String query = request.getURI().getQuery();
                String token = getQueryParam(query, "token");
                String senderType = getQueryParam(query, "senderType");
                if (StringUtils.isEmpty(token)) {
                    log.warn("Chat WebSocket 握手失败: 缺少token, orderId={}", orderId);
                    return false;
                }
                if (StringUtils.isEmpty(senderType)) {
                    senderType = "STUDENT";
                }

                LoginUser loginUser = validateToken(token);
                if (loginUser == null) {
                    log.warn("Chat WebSocket 握手失败: token无效, orderId={}", orderId);
                    return false;
                }

                Long senderId = loginUser.getUserId();
                String senderName = loginUser.getUser() != null ? loginUser.getUser().getNickName() : loginUser.getUsername();
                if (StringUtils.isEmpty(senderName)) {
                    senderName = loginUser.getUsername();
                }

                attributes.put("orderId", orderId);
                attributes.put("senderId", senderId);
                attributes.put("senderType", senderType);
                attributes.put("senderName", senderName);
                attributes.put("loginUser", loginUser);
                log.info("Chat WebSocket 连接建立: orderId={}, senderId={}, senderType={}, user={}",
                        orderId, senderId, senderType, senderName);
                return true;
            }

            @Override
            public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                        WebSocketHandler wsHandler, Exception exception) {
            }
        };
    }

    private HandshakeInterceptor handshakeInterceptor() {
        return new HandshakeInterceptor() {
            @Override
            public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                            WebSocketHandler wsHandler, Map<String, Object> attributes) {
                // 从URI路径提取orderId
                String path = request.getURI().getPath();
                String orderId = extractPathSegment(path, "delivery");
                if (StringUtils.isEmpty(orderId)) {
                    log.warn("WebSocket握手失败: 缺少orderId");
                    return false;
                }

                // 从query参数提取token
                String query = request.getURI().getQuery();
                String token = getQueryParam(query, "token");
                if (StringUtils.isEmpty(token)) {
                    log.warn("WebSocket握手失败: 缺少token, orderId={}", orderId);
                    return false;
                }

                // 验证token并获取用户
                LoginUser loginUser = validateToken(token);
                if (loginUser == null) {
                    log.warn("WebSocket握手失败: token无效, orderId={}", orderId);
                    return false;
                }

                // 将orderId存入session属性供handler使用
                attributes.put("orderId", orderId);
                attributes.put("loginUser", loginUser);
                log.info("WebSocket连接建立: orderId={}, user={}", orderId, loginUser.getUsername());
                return true;
            }

            @Override
            public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response,
                                        WebSocketHandler wsHandler, Exception exception) {
            }
        };
    }

    private LoginUser validateToken(String token) {
        try {
            Claims claims = Jwts.parser()
                    .setSigningKey(tokenSecret)
                    .parseClaimsJws(token)
                    .getBody();
            String uuid = (String) claims.get("login_user_key");
            if (StringUtils.isEmpty(uuid)) {
                return null;
            }
            String redisKey = CacheConstants.LOGIN_TOKEN_KEY + uuid;
            return redisCache.getCacheObject(redisKey);
        } catch (Exception e) {
            log.error("Token验证失败: {}", e.getMessage());
            return null;
        }
    }

    /**
     * 提取URI路径中指定前缀后的段
     * 例: /ws/delivery/123 → 提取 "123"
     */
    private String extractPathSegment(String path, String prefix) {
        if (StringUtils.isEmpty(path)) return null;
        int idx = path.indexOf("/" + prefix + "/");
        if (idx < 0) return null;
        String segment = path.substring(idx + prefix.length() + 2);
        if (segment.contains("/")) {
            segment = segment.substring(0, segment.indexOf("/"));
        }
        return segment;
    }

    /**
     * 从query字符串中提取参数值
     */
    private String getQueryParam(String query, String paramName) {
        if (StringUtils.isEmpty(query)) return null;
        for (String pair : query.split("&")) {
            String[] kv = pair.split("=", 2);
            if (kv.length == 2 && paramName.equals(kv[0])) {
                return kv[1];
            }
        }
        return null;
    }
}
