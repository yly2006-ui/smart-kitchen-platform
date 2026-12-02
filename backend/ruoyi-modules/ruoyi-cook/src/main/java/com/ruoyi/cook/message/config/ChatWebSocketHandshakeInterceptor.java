package com.ruoyi.cook.message.config;

import java.util.Map;
import com.ruoyi.common.core.constant.SecurityConstants;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.security.service.TokenService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.system.api.model.LoginUser;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.http.server.ServletServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;

/**
 * WebSocket 握手拦截器 - 验证 Token 鉴权，将用户ID注入会话属性
 */
@Component
public class ChatWebSocketHandshakeInterceptor implements HandshakeInterceptor
{
    public static final String ATTR_USER_ID = "ws_user_id";

    @Autowired
    private TokenService tokenService;

    /**
     * 握手前：从请求中解析 Token，验证登录态，将用户ID存入 attributes
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
            Map<String, Object> attributes)
    {
        if (!(request instanceof ServletServerHttpRequest servletRequest))
        {
            throw new ServiceException("WebSocket请求无效");
        }
        HttpServletRequest httpRequest = servletRequest.getServletRequest();
        String token = resolveToken(httpRequest);
        LoginUser loginUser = tokenService.getLoginUser(token);
        if (loginUser == null || loginUser.getUserid() == null)
        {
            throw new ServiceException("登录已失效，请重新登录");
        }
        tokenService.verifyToken(loginUser);
        attributes.put(ATTR_USER_ID, loginUser.getUserid());
        return true;
    }

    /**
     * 握手后（空实现）
     */
    @Override
    public void afterHandshake(ServerHttpRequest request, ServerHttpResponse response, WebSocketHandler wsHandler,
            Exception exception)
    {
    }

    /**
     * 从请求中提取 Token：优先 Header，其次 query 参数 token，最后 Authorization 头
     */
    private String resolveToken(HttpServletRequest request)
    {
        String token = SecurityUtils.getToken(request);
        if (token != null && !token.isBlank())
        {
            return token;
        }
        String queryToken = request.getParameter("token");
        if (queryToken != null && !queryToken.isBlank())
        {
            return SecurityUtils.replaceTokenPrefix(queryToken);
        }
        String auth = request.getParameter(SecurityConstants.AUTHORIZATION_HEADER);
        if (auth != null && !auth.isBlank())
        {
            return SecurityUtils.replaceTokenPrefix(auth);
        }
        return null;
    }
}
