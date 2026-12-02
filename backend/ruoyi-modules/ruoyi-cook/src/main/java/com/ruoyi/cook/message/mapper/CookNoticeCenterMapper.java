package com.ruoyi.cook.message.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.cook.message.vo.NoticeItemVo;

/**
 * 通知中心 Mapper - 查询用户通知列表
 */
public interface CookNoticeCenterMapper
{
    /** 查询用户的通知列表 */
    List<NoticeItemVo> selectNoticeList(@Param("userId") Long userId);
}
