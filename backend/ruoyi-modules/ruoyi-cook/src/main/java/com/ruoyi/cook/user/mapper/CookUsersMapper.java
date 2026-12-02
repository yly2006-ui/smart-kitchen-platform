package com.ruoyi.cook.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.cook.user.domain.CookUsers;

public interface CookUsersMapper extends BaseMapper<CookUsers>
{
    int updateCookUsers(CookUsers cookUsers);
}
