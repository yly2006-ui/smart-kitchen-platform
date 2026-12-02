package com.ruoyi.cook.message.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.cook.message.domain.CookMessages;
import com.ruoyi.cook.message.vo.ChatMessageVo;
import com.ruoyi.cook.message.vo.GroupChatMessageVo;

/**
 * 消息 Mapper - 查询会话消息列表、消息详情（含发送者信息）
 */
public interface CookMessagesMapper extends BaseMapper<CookMessages>
{
    /** 查询会话消息列表（含发送者昵称、头像、是否自己发送） */
    List<ChatMessageVo> selectConversationMessages(@Param("conversationId") Long conversationId,
            @Param("currentUserId") Long currentUserId);

    /** 根据消息ID查询消息 VO */
    ChatMessageVo selectMessageVoById(@Param("id") Long id, @Param("currentUserId") Long currentUserId);

    /** 查询群聊消息列表（含群组信息、发送者信息） */
    List<GroupChatMessageVo> selectGroupMessages(@Param("groupId") Long groupId,
            @Param("conversationId") Long conversationId, @Param("currentUserId") Long currentUserId);
}
