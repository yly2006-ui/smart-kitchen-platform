package com.ruoyi.cook.message.websocket;

import java.io.IOException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.cook.message.config.ChatWebSocketHandshakeInterceptor;
import com.ruoyi.cook.message.dto.WsChatRequest;
import com.ruoyi.cook.message.service.IChatService;
import com.ruoyi.cook.message.vo.ChatMessageVo;
import com.ruoyi.cook.message.vo.GroupChatMessageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * WebSocket 聊天处理器 - 管理用户连接，处理消息收发、已读、心跳
 */
@Component
public class ChatWebSocketHandler extends TextWebSocketHandler
{
    private static final DateTimeFormatter PEAK_DATE_FORMATTER = DateTimeFormatter.BASIC_ISO_DATE;
    private static final String PEAK_KEY_PREFIX = "cook:dashboard:ws:peak:";
    private static final Duration PEAK_TTL = Duration.ofDays(3);

    @Autowired
    private OnlineSessionRegistry sessionRegistry;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private IChatService chatService;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 连接建立后：注册会话，刷新在线峰值
     */
    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception
    {
        Long userId = getUserId(session);
        sessionRegistry.register(userId, session);
        refreshTodayPeak();
        send(session, "connected", Map.of("userId", userId));
    }

    /**
     * 处理文本消息：根据 type 分发到发送、已读、心跳等处理逻辑
     */
    @Override
    protected void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception
    {
        Long userId = getUserId(session);
        WsChatRequest request = objectMapper.readValue(message.getPayload(), WsChatRequest.class);
        String type = request.getType() == null ? "" : request.getType().trim();
        switch (type)
        {
            case "send" -> handleSend(session, userId, request);
            case "send_group" -> handleSendGroup(session, userId, request);
            case "read" -> handleRead(session, userId, request);
            case "ping" -> {
                sessionRegistry.heartbeat(userId);
                send(session, "pong", Map.of("ts", System.currentTimeMillis()));
            }
            default -> send(session, "error", Map.of("message", "不支持的消息类型"));
        }
    }

    /**
     * 传输异常时清理会话
     */
    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception
    {
        cleanup(session);
    }

    /**
     * 连接关闭后清理会话
     */
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception
    {
        cleanup(session);
    }

    /**
     * 查询指定自然日的 WebSocket 在线峰值。
     */
    public long getPeakOnlineUserCount(LocalDate date)
    {
        try
        {
            String value = stringRedisTemplate.opsForValue().get(peakKey(date));
            return value == null ? 0L : Long.parseLong(value);
        }
        catch (Exception ignored)
        {
            return 0L;
        }
    }

    /** 当前在线用户数（委托 Registry，供仪表盘使用） */
    public long getOnlineUserCount()
    {
        return sessionRegistry.getOnlineUserCount();
    }

    public void pushToUsers(List<Long> userIds, String type, Object data) throws IOException
    {
        for (Long userId : userIds)
        {
            Set<WebSocketSession> sessions = sessionRegistry.getSessions(userId);
            for (WebSocketSession session : sessions)
            {
                send(session, type, data);
            }
        }
    }

    /**
     * 处理私聊消息发送：保存消息并向会话成员推送
     */
    private void handleSend(WebSocketSession session, Long userId, WsChatRequest request) throws IOException
    {
        try
        {
            ChatMessageVo message = chatService.sendText(userId, request.getConversationId(), request.getContent(), request.getMediaId());
            List<Long> memberUserIds = chatService.listConversationMemberUserIds(request.getConversationId());
            pushToUsers(memberUserIds, "message", message);
        }
        catch (ServiceException e)
        {
            send(session, "error", Map.of("message", e.getMessage()));
        }
    }

    /**
     * 处理消息已读回执
     */
    private void handleRead(WebSocketSession session, Long userId, WsChatRequest request) throws IOException
    {
        chatService.markRead(userId, request.getConversationId(), request.getLastReadMessageId());
        send(session, "read", Map.of(
                "conversationId", request.getConversationId(),
                "lastReadMessageId", request.getLastReadMessageId()));
    }

    /**
     * 处理群聊消息发送：保存消息并向群成员推送
     */
    private void handleSendGroup(WebSocketSession session, Long userId, WsChatRequest request) throws IOException
    {
        try
        {
            GroupChatMessageVo message = chatService.sendGroupText(userId, request.getGroupId(), request.getContent(), request.getMediaId());
            List<Long> memberUserIds = chatService.listGroupMemberUserIds(request.getGroupId());
            pushToUsers(memberUserIds, "group_message", message);
        }
        catch (ServiceException e)
        {
            send(session, "error", Map.of("message", e.getMessage()));
        }
    }

    /**
     * 向单个会话发送 JSON 格式消息
     */
    private void send(WebSocketSession session, String type, Object data) throws IOException
    {
        if (!session.isOpen())
        {
            return;
        }
        String payload = objectMapper.writeValueAsString(Map.of("type", type, "data", data));
        session.sendMessage(new TextMessage(payload));
    }

    /**
     * 从在线映射中移除当前会话，刷新峰值
     */
    private void cleanup(WebSocketSession session)
    {
        Long userId = getUserId(session);
        sessionRegistry.unregister(userId, session);
        refreshTodayPeak();
    }

    /**
     * 连接建立或关闭后刷新当天在线峰值，Redis 不可用时不影响聊天链路。
     */
    private void refreshTodayPeak()
    {
        long current = sessionRegistry.getOnlineUserCount();
        String key = peakKey(LocalDate.now());
        try
        {
            String value = stringRedisTemplate.opsForValue().get(key);
            long existed = value == null ? 0L : Long.parseLong(value);
            if (current > existed)
            {
                stringRedisTemplate.opsForValue().set(key, String.valueOf(current), PEAK_TTL);
            }
            else if (value != null)
            {
                stringRedisTemplate.expire(key, PEAK_TTL);
            }
        }
        catch (Exception ignored)
        {
        }
    }

    private String peakKey(LocalDate date)
    {
        return PEAK_KEY_PREFIX + date.format(PEAK_DATE_FORMATTER);
    }

    /**
     * 从会话属性中获取用户ID（握手阶段注入）
     */
    private Long getUserId(WebSocketSession session)
    {
        Object value = session.getAttributes().get(ChatWebSocketHandshakeInterceptor.ATTR_USER_ID);
        return value instanceof Long ? (Long) value : Long.valueOf(String.valueOf(value));
    }
}
