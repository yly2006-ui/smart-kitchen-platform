package com.ruoyi.cook.common.security;

import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.security.utils.SecurityUtils;

public final class CookSecurityHelper
{
    private CookSecurityHelper()
    {
    }

    public static Long requireUserId()
    {
        Long userId = SecurityUtils.getUserId();
        if (userId == null)
        {
            throw new ServiceException("请先登录");
        }
        return userId;
    }
}
