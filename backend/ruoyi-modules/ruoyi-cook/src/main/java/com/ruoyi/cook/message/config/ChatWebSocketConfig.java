package com.ruoyi.cook.message.config;

import com.ruoyi.cook.message.websocket.ChatWebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

/**
 * WebSocket 配置 - 注册聊天 WebSocket 端点
 */
@Configuration
@EnableWebSocket
public class ChatWebSocketConfig implements WebSocketConfigurer
{
    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    @Autowired
    private ChatWebSocketHandshakeInterceptor chatWebSocketHandshakeInterceptor;

    /**
     * 注册 WebSocket 处理器，绑定 /ws/chat 路径，配置拦截器和跨域
     */
    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry)
    {
        registry.addHandler(chatWebSocketHandler, "/ws/chat")
                .addInterceptors(chatWebSocketHandshakeInterceptor)
                .setAllowedOriginPatterns("*");
    }
}
