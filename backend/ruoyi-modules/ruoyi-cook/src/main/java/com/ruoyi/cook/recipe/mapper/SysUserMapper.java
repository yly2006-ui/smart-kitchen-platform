package com.ruoyi.cook.recipe.mapper;

import org.apache.ibatis.annotations.Select;

/**
 * 系统用户表 sys_user 查询（仅查昵称作回退）
 */
public interface SysUserMapper {

    @Select("SELECT nick_name FROM sys_user WHERE user_id = #{userId} LIMIT 1")
    String selectNickNameById(Long userId);
}
