package com.ruoyi.cook.common.security;

import com.ruoyi.common.security.utils.SecurityUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 对用户端登录态接口做封禁校验；管理端权限接口不受影响。
 */
@Aspect
@Component
public class UserPenaltyAspect
{
    @Autowired
    private UserPenaltyGuardService userPenaltyGuardService;

    @Around("within(com.ruoyi.cook..*) && (@within(com.ruoyi.common.security.annotation.RequiresLogin) || @annotation(com.ruoyi.common.security.annotation.RequiresLogin))")
    public Object checkUserPenalty(ProceedingJoinPoint joinPoint) throws Throwable
    {
        Long userId = SecurityUtils.getUserId();
        if (userId != null)
        {
            userPenaltyGuardService.assertNotBanned(userId);
        }
        return joinPoint.proceed();
    }
}
