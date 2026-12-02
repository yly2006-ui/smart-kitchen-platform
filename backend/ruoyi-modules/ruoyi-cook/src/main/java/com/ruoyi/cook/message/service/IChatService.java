package com.ruoyi.cook.message.service;

import java.util.List;
import com.ruoyi.cook.common.domain.vo.PageVo;
import com.ruoyi.cook.message.vo.ChatConversationVo;
import com.ruoyi.cook.message.vo.ChatMessageVo;
import com.ruoyi.cook.message.vo.GroupChatMessageVo;
import com.ruoyi.cook.message.vo.GroupConversationItemVo;
import com.ruoyi.cook.message.vo.GroupChatRoomVo;
import com.ruoyi.cook.message.vo.GroupNoticeVo;
import com.ruoyi.cook.message.vo.MessageUnreadSummaryVo;
import com.ruoyi.cook.message.vo.NoticeItemVo;
import com.ruoyi.cook.message.vo.PrivateConversationItemVo;
import com.ruoyi.cook.message.vo.MessageSearchResultVo;
import com.ruoyi.cook.message.vo.GroupDetailVo;

/**
 * 聊天服务接口 - 私信/群聊会话管理、消息发送查询、群组管理
 */
public interface IChatService
{
    /**
     * 创建或获取单聊会话（不存在则新建）
     */
    ChatConversationVo createSingleConversation(Long targetUserId);

    /**
     * 消息中心-私信列表，支持关键词搜索
     */
    PageVo<PrivateConversationItemVo> listPrivateConversations(Integer page, Integer pageSize);

    /**
     * 消息中心-群聊列表，支持关键词搜索
     */
    PageVo<GroupConversationItemVo> listGroupConversations(Integer page, Integer pageSize);

    /**
     * 消息未读汇总，区分私信/群聊
     */
    MessageUnreadSummaryVo getUnreadSummary();

    /**
     * 消息中心-通知列表
     */
    PageVo<NoticeItemVo> listNotices(Integer page, Integer pageSize);

    /**
     * 消息中心统一搜索（私信+群聊）
     */
    MessageSearchResultVo searchConversations(String keyword, String scene, Integer page, Integer pageSize);

    /**
     * 查询私聊会话的消息列表
     */
    PageVo<ChatMessageVo> listMessages(Long conversationId, Integer page, Integer pageSize);

    /**
     * 查询群聊消息列表
     */
    GroupChatRoomVo listGroupMessages(Long groupId, Integer page, Integer pageSize);

    /**
     * 标记会话为已读
     */
    void markRead(Long conversationId, Long lastReadMessageId);

    /**
     * 指定用户标记会话已读（WebSocket 使用）
     */
    void markRead(Long userId, Long conversationId, Long lastReadMessageId);

    /**
     * 发送文本消息，可附带图片
     * @param mediaId 可选，图片资源ID
     */
    ChatMessageVo sendText(Long userId, Long conversationId, String content, Long mediaId);

    /**
     * 发送分享消息（私聊）
     */
    ChatMessageVo sendShareMessage(Long userId, Long conversationId, Long postId, String text);

    /**
     * 发送分享消息（群聊）
     */
    GroupChatMessageVo sendGroupShareMessage(Long userId, Long groupId, Long postId, String text);

    /**
     * 发送菜谱分享消息（私聊）
     */
    ChatMessageVo sendRecipeShareMessage(Long userId, Long conversationId, Long recipeId, String text);

    /**
     * 发送菜谱分享消息（群聊）
     */
    GroupChatMessageVo sendGroupRecipeShareMessage(Long userId, Long groupId, Long recipeId, String text);

    /**
     * 发送群聊文本消息，可附带图片
     * @param mediaId 可选，图片资源ID
     */
    GroupChatMessageVo sendGroupText(Long groupId, String content, Long mediaId);

    /**
     * 指定用户发送群聊文本消息（WebSocket 使用），可附带图片
     * @param mediaId 可选，图片资源ID
     */
    GroupChatMessageVo sendGroupText(Long userId, Long groupId, String content, Long mediaId);

    /**
     * 创建群组
     */
    GroupDetailVo createGroup(String name, String icon, String color, String intro, String notice, List<Long> memberUserIds);

    /**
     * 获取群组详情
     */
    GroupDetailVo getGroupDetail(Long groupId);

    /**
     * 邀请成员加入群组
     */
    void inviteGroupMembers(Long groupId, List<Long> memberUserIds);

    /**
     * 当前用户退出群组。
     */
    void leaveGroup(Long groupId);

    /**
     * 查询会话成员用户ID列表
     */
    List<Long> listConversationMemberUserIds(Long conversationId);

    /**
     * 查询群组成员用户ID列表
     */
    List<Long> listGroupMemberUserIds(Long groupId);

    /**
     * 设置群管理员（仅群主）
     */
    void setAdmin(Long groupId, Long userId);

    /**
     * 发布群公告
     */
    void createGroupNotice(Long groupId, String title, String content);

    /**
     * 删除群公告（软删除）
     */
    void deleteGroupNotice(Long groupId, Long noticeId);

    /**
     * 查询群公告列表
     */
    PageVo<GroupNoticeVo> listGroupNotices(Long groupId, Integer page, Integer pageSize);
}
