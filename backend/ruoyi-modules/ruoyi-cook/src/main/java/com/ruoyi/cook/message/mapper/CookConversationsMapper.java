package com.ruoyi.cook.message.mapper;

import java.util.List;
import java.util.Date;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.cook.message.domain.CookConversations;
import com.ruoyi.cook.message.vo.ChatConversationVo;
import com.ruoyi.cook.message.vo.GroupConversationItemVo;
import com.ruoyi.cook.message.vo.MessageUnreadSummaryVo;
import com.ruoyi.cook.message.vo.PrivateConversationItemVo;

/**
 * 会话 Mapper - 单聊/群聊会话查询、会话列表、最后消息更新
 */
public interface CookConversationsMapper extends BaseMapper<CookConversations>
{
    /** 查询单聊会话ID（双方参与且类型为 single） */
    Long selectSingleConversationId(@Param("userId") Long userId, @Param("targetUserId") Long targetUserId);

    /** 查询当前用户的所有会话列表 */
    List<ChatConversationVo> selectUserConversations(@Param("userId") Long userId);

    /** 根据会话ID查询会话 VO */
    ChatConversationVo selectConversationVoById(@Param("userId") Long userId, @Param("conversationId") Long conversationId);

    /** 更新会话的最后一条消息信息 */
    int updateConversationLastMessage(@Param("conversationId") Long conversationId, @Param("lastMessageId") Long lastMessageId,
            @Param("lastMessagePreview") String lastMessagePreview, @Param("lastMessageAt") Date lastMessageAt);

    /** 查询消息中心-私信列表（支持关键词模糊搜索） */
    List<PrivateConversationItemVo> selectPrivateConversations(@Param("userId") Long userId, @Param("keyword") String keyword);

    /** 查询消息中心-群聊列表（支持关键词模糊搜索） */
    List<GroupConversationItemVo> selectGroupConversations(@Param("userId") Long userId, @Param("keyword") String keyword);

    /** 查询消息未读汇总 */
    MessageUnreadSummaryVo selectUnreadSummary(@Param("userId") Long userId);
}
