package com.ruoyi.cook.message.websocket;

import java.io.IOException;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.WebSocketSession;

/**
 * WebSocket 在线会话注册中心 —— 管理在线用户会话，提供在线判定。
 * ChatWebSocketHandler 负责注册/注销，ChatServiceImpl 负责查询在线状态。
 */
@Component
public class OnlineSessionRegistry
{
    private final Map<Long, Set<WebSocketSession>> userSessions = new ConcurrentHashMap<>();
    private final Map<Long, Long> lastHeartbeat = new ConcurrentHashMap<>();

    public void register(Long userId, WebSocketSession session)
    {
        userSessions.computeIfAbsent(userId, key -> ConcurrentHashMap.newKeySet()).add(session);
        lastHeartbeat.put(userId, System.currentTimeMillis());
    }

    public void unregister(Long userId, WebSocketSession session)
    {
        Set<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null)
        {
            return;
        }
        sessions.remove(session);
        if (sessions.isEmpty())
        {
            userSessions.remove(userId);
            lastHeartbeat.remove(userId);
        }
    }

    /** 心跳续期 */
    public void heartbeat(Long userId)
    {
        lastHeartbeat.put(userId, System.currentTimeMillis());
    }

    public boolean isUserOnline(Long userId)
    {
        Set<WebSocketSession> sessions = userSessions.get(userId);
        if (sessions == null || sessions.isEmpty())
        {
            return false;
        }
        Long lastBeat = lastHeartbeat.get(userId);
        if (lastBeat == null)
        {
            return false;
        }
        return System.currentTimeMillis() - lastBeat < 60000;
    }

    public long getOnlineUserCount()
    {
        return userSessions.size();
    }

    /** 获取某用户的在线会话集合（只读），供消息推送使用 */
    public Set<WebSocketSession> getSessions(Long userId)
    {
        Set<WebSocketSession> sessions = userSessions.get(userId);
        return sessions == null ? Collections.emptySet() : Collections.unmodifiableSet(sessions);
    }

    /** 每分钟清理超过60秒没心跳的死session */
    @Scheduled(fixedRate = 60000)
    public void cleanup()
    {
        long now = System.currentTimeMillis();
        lastHeartbeat.forEach((userId, lastBeat) ->
        {
            if (now - lastBeat > 60000)
            {
                Set<WebSocketSession> sessions = userSessions.remove(userId);
                lastHeartbeat.remove(userId);
                if (sessions != null)
                {
                    for (WebSocketSession session : sessions)
                    {
                        try
                        {
                            session.close(CloseStatus.SESSION_NOT_RELIABLE);
                        }
                        catch (IOException ignored)
                        {
                        }
                    }
                }
            }
        });
    }
}
