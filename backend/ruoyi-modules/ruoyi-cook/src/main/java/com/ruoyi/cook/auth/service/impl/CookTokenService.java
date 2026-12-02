
package com.ruoyi.cook.auth.service.impl;

import com.ruoyi.common.core.utils.uuid.IdUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class CookTokenService {

    private final StringRedisTemplate stringRedisTemplate;

    private static final String ACCESS_TOKEN_PREFIX = "cook:token:access:";
    private static final String REFRESH_TOKEN_PREFIX = "cook:token:refresh:";
    private static final long ACCESS_TOKEN_EXPIRE = 7200L;
    private static final long REFRESH_TOKEN_EXPIRE = 86400L;

    public String createToken(Long userId, String phone) {
        String token = IdUtils.fastUUID();
        String key = ACCESS_TOKEN_PREFIX + token;
        stringRedisTemplate.opsForValue().set(key, userId.toString(), ACCESS_TOKEN_EXPIRE, TimeUnit.SECONDS);
        log.info("创建访问令牌: userId={}", userId);
        return token;
    }

    public String createRefreshToken(Long userId) {
        String token = IdUtils.fastUUID();
        String key = REFRESH_TOKEN_PREFIX + token;
        stringRedisTemplate.opsForValue().set(key, userId.toString(), REFRESH_TOKEN_EXPIRE, TimeUnit.SECONDS);
        return token;
    }

    public void logout() {
        String token = "";
        if (token != null && !token.isEmpty()) {
            String key = ACCESS_TOKEN_PREFIX + token;
            stringRedisTemplate.delete(key);
            log.info("用户登出，删除令牌");
        }
    }

    public Long getUserId(String token) {
        String key = ACCESS_TOKEN_PREFIX + token;
        String userId = stringRedisTemplate.opsForValue().get(key);
        if (userId != null) {
            stringRedisTemplate.expire(key, ACCESS_TOKEN_EXPIRE, TimeUnit.SECONDS);
            return Long.parseLong(userId);
        }
        return null;
    }
}
