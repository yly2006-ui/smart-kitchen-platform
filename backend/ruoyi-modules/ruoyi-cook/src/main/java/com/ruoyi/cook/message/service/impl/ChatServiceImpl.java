package com.ruoyi.cook.message.service.impl;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.io.IOException;
import java.time.Duration;
import java.time.Year;
import java.util.stream.Collectors;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.alibaba.fastjson2.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.cook.common.domain.vo.PageVo;
import com.ruoyi.cook.common.security.UserPenaltyGuardService;
import com.ruoyi.cook.group.domain.CookGroups;
import com.ruoyi.cook.group.domain.CookGroupNotices;
import com.ruoyi.cook.group.mapper.CookGroupsMapper;
import com.ruoyi.cook.operation.mapper.OperationAdminMapper;
import com.ruoyi.cook.group.mapper.CookGroupNoticesMapper;
import com.ruoyi.cook.message.domain.CookConversationMembers;
import com.ruoyi.cook.message.domain.CookConversations;
import com.ruoyi.cook.message.domain.CookMessages;
import com.ruoyi.cook.message.mapper.CookNoticeCenterMapper;
import com.ruoyi.cook.message.mapper.CookConversationMembersMapper;
import com.ruoyi.cook.message.mapper.CookConversationsMapper;
import com.ruoyi.cook.message.mapper.CookMessagesMapper;
import com.ruoyi.cook.message.service.IChatService;
import com.ruoyi.cook.message.vo.ChatConversationVo;
import com.ruoyi.cook.message.vo.ChatMessageVo;
import com.ruoyi.cook.message.vo.GroupChatRoomVo;
import com.ruoyi.cook.message.vo.GroupChatMessageVo;
import com.ruoyi.cook.message.vo.GroupConversationItemVo;
import com.ruoyi.cook.message.vo.MessageUnreadSummaryVo;
import com.ruoyi.cook.message.vo.NoticeItemVo;
import com.ruoyi.cook.message.vo.PrivateConversationItemVo;
import com.ruoyi.cook.message.vo.MessageSearchResultVo;
import com.ruoyi.cook.message.vo.GroupDetailVo;
import com.ruoyi.cook.message.vo.GroupMemberVo;
import com.ruoyi.cook.message.vo.GroupNoticeVo;
import com.ruoyi.cook.message.websocket.ChatWebSocketHandler;
import com.ruoyi.cook.message.websocket.OnlineSessionRegistry;
import com.ruoyi.cook.operation.service.ICookOperationService;
import com.ruoyi.cook.operation.vo.MediaAssetVo;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import com.ruoyi.cook.interaction.service.IFollowService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 聊天服务实现 - 私信/群聊会话、消息发送查询、群组管理
 */
@Service
public class ChatServiceImpl implements IChatService
{
    /** 单聊类型常量 */
    private static final String CONVERSATION_TYPE_SINGLE = "single";
    /** 群聊类型常量 */
    private static final String CONVERSATION_TYPE_GROUP = "group";
    /** 成员正常状态 */
    private static final String MEMBER_STATUS_NORMAL = "normal";
    /** 成员已退出状态 */
    private static final String MEMBER_STATUS_LEFT = "left";
    /** 群组正常状态 */
    private static final String GROUP_STATUS_ACTIVE = "active";
    /** 群组警告状态 */
    private static final String GROUP_STATUS_WARN = "warn";
    /** 消息类型-分享 */
    private static final String MESSAGE_TYPE_SHARE = "share";
    private static final String MESSAGE_TYPE_TEXT = "text";
    /** 消息状态-正常 */
    private static final String MESSAGE_STATUS_NORMAL = "normal";
    /** 默认页码 */
    private static final int DEFAULT_PAGE = 1;
    /** 默认每页条数 */
    private static final int DEFAULT_PAGE_SIZE = 20;
    /** 每页最大条数 */
    private static final int MAX_PAGE_SIZE = 100;
    /** 消息内容最大长度 */
    private static final int MAX_TEXT_LENGTH = 1000;
    /** 预览截取最大长度 */
    private static final int PREVIEW_MAX_LENGTH = 50;

    /** 会话 Mapper */
    @Autowired
    private CookConversationsMapper conversationsMapper;

    /** 会话成员 Mapper */
    @Autowired
    private CookConversationMembersMapper conversationMembersMapper;

    /** 消息 Mapper */
    @Autowired
    private CookMessagesMapper messagesMapper;

    /** 用户 Mapper */
    @Autowired
    private CookUsersMapper usersMapper;

    /** 群组 Mapper */
    @Autowired
    private CookGroupsMapper groupsMapper;

    /** 通知中心 Mapper */
    @Autowired
    private CookNoticeCenterMapper noticeCenterMapper;

    /** 群公告 Mapper */
    @Autowired
    private CookGroupNoticesMapper groupNoticesMapper;

    /** 用户处罚状态守卫 */
    @Autowired
    private UserPenaltyGuardService userPenaltyGuardService;

    @Autowired
    private OperationAdminMapper operationAdminMapper;

    @Autowired
    @Lazy
    private ChatWebSocketHandler chatWebSocketHandler;

    @Autowired
    private OnlineSessionRegistry sessionRegistry;

    /** 媒体资源服务 */
    @Autowired
    private ICookOperationService operationService;

    /** 关注服务 */
    @Autowired
    private IFollowService followService;

    /**
     * 创建或获取单聊会话：若已存在则直接返回，否则新建会话并插入双方成员
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatConversationVo createSingleConversation(Long targetUserId)
    {
        Long userId = requireUserId();
        validateTargetUser(userId, targetUserId);
        Long conversationId = conversationsMapper.selectSingleConversationId(userId, targetUserId);
        if (conversationId == null)
        {
            Date now = new Date();
            CookConversations conversation = new CookConversations();
            conversation.setType(CONVERSATION_TYPE_SINGLE);
            conversation.setTargetId(targetUserId);
            conversation.setCreatedAt(now);
            conversation.setUpdatedAt(now);
            conversationsMapper.insert(conversation);
            conversationId = conversation.getId();
            insertMember(conversationId, userId, now);
            insertMember(conversationId, targetUserId, now);
        }
        ChatConversationVo conversation = conversationsMapper.selectConversationVoById(userId, conversationId);
        if (conversation == null)
        {
            throw new ServiceException("会话不存在");
        }
        return conversation;
    }

    /**
     * 消息中心-私信列表，支持关键词模糊搜索昵称/用户ID
     */
    @Override
    public PageVo<PrivateConversationItemVo> listPrivateConversations(Integer page, Integer pageSize)
    {
        Long userId = requireUserId();
        startPage(page, pageSize);
        List<PrivateConversationItemVo> rows = conversationsMapper.selectPrivateConversations(userId, null);
        rows.forEach(item -> {
            item.setRelativeTime(toRelativeTime(item.getLastMessageAt()));
            item.setIsOnline(sessionRegistry.isUserOnline(item.getTargetUserId()));
        });
        PageVo<PrivateConversationItemVo> result = toPage(rows, page, pageSize);
        result.setTotalUnreadCount(rows.stream().mapToInt(i -> i.getUnreadCount() != null ? i.getUnreadCount() : 0).sum());
        return result;
    }

    /**
     * 消息中心-群聊列表，支持关键词模糊搜索群名
     */
    @Override
    public PageVo<GroupConversationItemVo> listGroupConversations(Integer page, Integer pageSize)
    {
        Long userId = requireUserId();
        startPage(page, pageSize);
        List<GroupConversationItemVo> rows = conversationsMapper.selectGroupConversations(userId, null);
        rows.forEach(item -> item.setRelativeTime(toRelativeTime(item.getLastMessageAt())));
        PageVo<GroupConversationItemVo> result = toPage(rows, page, pageSize);
        result.setTotalUnreadCount(rows.stream().mapToInt(i -> i.getUnreadCount() != null ? i.getUnreadCount() : 0).sum());
        return result;
    }

    /**
     * 消息未读汇总：私信、群聊分开统计
     */
    @Override
    public MessageUnreadSummaryVo getUnreadSummary()
    {
        Long userId = requireUserId();
        MessageUnreadSummaryVo summary = conversationsMapper.selectUnreadSummary(userId);
        if (summary == null)
        {
            summary = new MessageUnreadSummaryVo();
        }
        summary.setPrivateUnreadCount(zeroIfNull(summary.getPrivateUnreadCount()));
        summary.setGroupUnreadCount(zeroIfNull(summary.getGroupUnreadCount()));
        summary.setTotalUnreadCount(zeroIfNull(summary.getTotalUnreadCount()));
        return summary;
    }

    /**
     * 消息中心-通知列表
     */
    @Override
    public PageVo<NoticeItemVo> listNotices(Integer page, Integer pageSize)
    {
        Long userId = requireUserId();
        startPage(page, pageSize);
        List<NoticeItemVo> rows = noticeCenterMapper.selectNoticeList(userId);
        rows.forEach(item -> item.setRelativeTime(toRelativeTime(item.getCreateTime())));
        return toPage(rows, page, pageSize);
    }

    /**
     * 消息中心统一搜索：同时搜索私信和群聊结果
     */
    @Override
    public MessageSearchResultVo searchConversations(String keyword, String scene, Integer page, Integer pageSize)
    {
        Long userId = requireUserId();
        String safeKeyword = normalizeKeyword(keyword);
        String safeScene = scene == null ? "all" : scene.trim().toLowerCase();
        if (!"private".equals(safeScene) && !"group".equals(safeScene) && !"all".equals(safeScene))
        {
            safeScene = "all";
        }

        MessageSearchResultVo result = new MessageSearchResultVo();
        boolean searchPrivate = "private".equals(safeScene) || "all".equals(safeScene);
        boolean searchGroup = "group".equals(safeScene) || "all".equals(safeScene);

        if (searchPrivate)
        {
            startPage(page, pageSize);
            List<PrivateConversationItemVo> privateRows = conversationsMapper.selectPrivateConversations(userId, safeKeyword);
            privateRows.forEach(item -> {
                item.setRelativeTime(toRelativeTime(item.getLastMessageAt()));
                item.setIsOnline(sessionRegistry.isUserOnline(item.getTargetUserId()));
            });
            result.setPrivateList(privateRows);
        }
        else
        {
            result.setPrivateList(java.util.Collections.emptyList());
        }

        if (searchGroup)
        {
            if (searchPrivate)
            {
                PageHelper.clearPage();
            }
            startPage(page, pageSize);
            List<GroupConversationItemVo> groupRows = conversationsMapper.selectGroupConversations(userId, safeKeyword);
            groupRows.forEach(item -> item.setRelativeTime(toRelativeTime(item.getLastMessageAt())));
            result.setGroupList(groupRows);
        }
        else
        {
            result.setGroupList(java.util.Collections.emptyList());
        }

        return result;
    }

    /**
     * 查询私聊会话的消息列表（需校验成员权限）
     */
    @Override
    public PageVo<ChatMessageVo> listMessages(Long conversationId, Integer page, Integer pageSize)
    {
        Long userId = requireUserId();
        requireActiveMember(conversationId, userId);
        startPage(page, pageSize);
        List<ChatMessageVo> rows = messagesMapper.selectConversationMessages(conversationId, userId);
        return toPage(rows, page, pageSize);
    }

    /**
     * 查询群聊消息列表（需校验群成员权限）
     */
    @Override
    public GroupChatRoomVo listGroupMessages(Long groupId, Integer page, Integer pageSize)
    {
        Long userId = requireUserId();
        Long conversationId = requireGroupConversationId(groupId);
        requireActiveMember(conversationId, userId);
        GroupDetailVo detail = getGroupDetail(groupId);
        startPage(page, pageSize);
        List<GroupChatMessageVo> rows = messagesMapper.selectGroupMessages(groupId, conversationId, userId);
        PageVo<GroupChatMessageVo> messagePage = toPage(rows, page, pageSize);

        GroupChatRoomVo room = new GroupChatRoomVo();
        room.setGroupId(detail.getGroupId());
        room.setGroupName(detail.getName());
        room.setMemberCount(detail.getMemberCount());
        room.setNotice(detail.getNotice());
        room.setLatestNotice(detail.getNotices() == null || detail.getNotices().isEmpty() ? null : detail.getNotices().get(0));
        room.setMessages(messagePage);
        return room;
    }

    /**
     * 标记会话为已读（自动获取当前用户）
     */
    @Override
    public void markRead(Long conversationId, Long lastReadMessageId)
    {
        markRead(requireUserId(), conversationId, lastReadMessageId);
    }

    /**
     * 指定用户标记会话已读（WebSocket 直接调用）
     */
    @Override
    public void markRead(Long userId, Long conversationId, Long lastReadMessageId)
    {
        if (conversationId == null)
        {
            throw new ServiceException("会话ID不能为空");
        }
        if (lastReadMessageId == null)
        {
            throw new ServiceException("最后已读消息ID不能为空");
        }
        requireActiveMember(conversationId, userId);
        if (markConversationRead(conversationId, userId, lastReadMessageId, new Date()) == 0)
        {
            throw new ServiceException("更新已读失败");
        }
    }

    /**
     * 发送文本消息：保存消息、更新会话最后消息、更新未读数
     * @param mediaId 可选，图片资源ID，有值时为图片消息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageVo sendText(Long userId, Long conversationId, String content, Long mediaId)
    {
        if (userId == null)
        {
            throw new ServiceException("用户未登录");
        }

        //查的是用户级别的处罚状态
        userPenaltyGuardService.assertNotBanned(userId);
        //全局禁言了吗
        userPenaltyGuardService.assertCanSendMessage(userId);
        //是活跃成员？
        requireActiveMember(conversationId, userId);
        Date now = new Date();

        CookMessages message = new CookMessages();
        message.setConversationId(conversationId);
        message.setSenderId(userId);
        message.setMessageType(MESSAGE_TYPE_TEXT);
        message.setContentJson(buildContentJson(content, mediaId));
        message.setStatus(MESSAGE_STATUS_NORMAL);
        message.setCreatedAt(now);
        message.setUpdatedAt(now);
        messagesMapper.insert(message);

        //把一条消息浓缩成一句短预览
        String preview = buildPreview(content, mediaId);
        //刷新会话的"最后一条消息"
        conversationsMapper.updateConversationLastMessage(conversationId, message.getId(), preview, now);
        //给别人未读 +1
        increaseUnreadForOthers(conversationId, userId, now);
        //把自己未读清零
        markConversationRead(conversationId, userId, message.getId(), now);

        ChatMessageVo result = messagesMapper.selectMessageVoById(message.getId(), userId);
        if (result == null)
        {
            throw new ServiceException("消息发送失败");
        }
        return result;
    }

    /**
     * 发送群聊文本消息：校验群会话和成员权限，保存并返回群聊消息
     * @param mediaId 可选，图片资源ID，有值时为图片消息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupChatMessageVo sendGroupText(Long groupId, String content, Long mediaId)
    {
        return sendGroupText(requireUserId(), groupId, content, mediaId);
    }

    /**
     * 指定用户发送群聊文本消息：供 WebSocket 复用会话属性中的用户ID。
     * @param mediaId 可选，图片资源ID，有值时为图片消息
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupChatMessageVo sendGroupText(Long userId, Long groupId, String content, Long mediaId)
    {
        if (userId == null)
        {
            throw new ServiceException("用户未登录");
        }
        userPenaltyGuardService.assertNotBanned(userId);
        userPenaltyGuardService.assertCanSendMessage(userId);
        Long conversationId = requireGroupConversationId(groupId);
        requireActiveMember(conversationId, userId);
        Date now = new Date();

        CookMessages message = new CookMessages();
        message.setConversationId(conversationId);
        message.setSenderId(userId);
        message.setMessageType(MESSAGE_TYPE_TEXT);
        message.setContentJson(buildContentJson(content, mediaId));
        message.setStatus(MESSAGE_STATUS_NORMAL);
        message.setCreatedAt(now);
        message.setUpdatedAt(now);
        messagesMapper.insert(message);

        String preview = buildPreview(content, mediaId);
        conversationsMapper.updateConversationLastMessage(conversationId, message.getId(), preview, now);
        increaseUnreadForOthers(conversationId, userId, now);
        markConversationRead(conversationId, userId, message.getId(), now);

        List<GroupChatMessageVo> rows = messagesMapper.selectGroupMessages(groupId, conversationId, userId);
        for (GroupChatMessageVo row : rows)
        {
            if (message.getId().equals(row.getId()))
            {
                return row;
            }
        }
        throw new ServiceException("群消息发送失败");
    }

    /**
     * 发送分享消息（私聊）：保存消息并更新会话状态，返回 ChatMessageVo。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageVo sendShareMessage(Long userId, Long conversationId, Long postId, String text)
    {
        if (userId == null) throw new ServiceException("用户未登录");
        userPenaltyGuardService.assertNotBanned(userId);
        userPenaltyGuardService.assertCanSendMessage(userId);
        requireActiveMember(conversationId, userId);
        if (postId == null) throw new ServiceException("动态ID不能为空");

        String safeText = text == null ? "" : text.trim();
        Date now = new Date();

        CookMessages message = new CookMessages();
        message.setConversationId(conversationId);
        message.setSenderId(userId);
        message.setMessageType(MESSAGE_TYPE_SHARE);
        message.setContentJson(JSON.toJSONString(Map.of(
                "text", safeText,
                "share", Map.of("type", "post", "postId", postId))));
        message.setStatus(MESSAGE_STATUS_NORMAL);
        message.setCreatedAt(now);
        message.setUpdatedAt(now);
        messagesMapper.insert(message);

        String preview = safeText.isEmpty() ? "分享了一个动态" : abbreviate(safeText);
        conversationsMapper.updateConversationLastMessage(conversationId, message.getId(), preview, now);
        increaseUnreadForOthers(conversationId, userId, now);
        markConversationRead(conversationId, userId, message.getId(), now);

        ChatMessageVo result = messagesMapper.selectMessageVoById(message.getId(), userId);
        if (result == null) throw new ServiceException("分享消息发送失败");
        return result;
    }

    /**
     * 发送分享消息（群聊）：保存消息并更新会话状态，返回 GroupChatMessageVo。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupChatMessageVo sendGroupShareMessage(Long userId, Long groupId, Long postId, String text)
    {
        if (userId == null) throw new ServiceException("用户未登录");
        userPenaltyGuardService.assertNotBanned(userId);
        userPenaltyGuardService.assertCanSendMessage(userId);
        Long conversationId = requireGroupConversationId(groupId);
        requireActiveMember(conversationId, userId);
        if (postId == null) throw new ServiceException("动态ID不能为空");

        String safeText = text == null ? "" : text.trim();
        Date now = new Date();

        CookMessages message = new CookMessages();
        message.setConversationId(conversationId);
        message.setSenderId(userId);
        message.setMessageType(MESSAGE_TYPE_SHARE);
        message.setContentJson(JSON.toJSONString(Map.of(
                "text", safeText,
                "share", Map.of("type", "post", "postId", postId))));
        message.setStatus(MESSAGE_STATUS_NORMAL);
        message.setCreatedAt(now);
        message.setUpdatedAt(now);
        messagesMapper.insert(message);

        String preview = safeText.isEmpty() ? "分享了一个动态" : abbreviate(safeText);
        conversationsMapper.updateConversationLastMessage(conversationId, message.getId(), preview, now);
        increaseUnreadForOthers(conversationId, userId, now);
        markConversationRead(conversationId, userId, message.getId(), now);

        List<GroupChatMessageVo> rows = messagesMapper.selectGroupMessages(groupId, conversationId, userId);
        for (GroupChatMessageVo row : rows)
        {
            if (message.getId().equals(row.getId())) return row;
        }
        throw new ServiceException("群分享消息发送失败");
    }

    /**
     * 发送菜谱分享消息（私聊）：保存消息并更新会话状态，返回 ChatMessageVo。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ChatMessageVo sendRecipeShareMessage(Long userId, Long conversationId, Long recipeId, String text)
    {
        if (userId == null) throw new ServiceException("用户未登录");
        userPenaltyGuardService.assertNotBanned(userId);
        userPenaltyGuardService.assertCanSendMessage(userId);
        requireActiveMember(conversationId, userId);
        if (recipeId == null) throw new ServiceException("菜谱ID不能为空");

        String safeText = text == null ? "" : text.trim();
        Date now = new Date();

        CookMessages message = new CookMessages();
        message.setConversationId(conversationId);
        message.setSenderId(userId);
        message.setMessageType(MESSAGE_TYPE_SHARE);
        message.setContentJson(JSON.toJSONString(Map.of(
                "text", safeText,
                "share", Map.of("type", "recipe", "recipeId", recipeId))));
        message.setStatus(MESSAGE_STATUS_NORMAL);
        message.setCreatedAt(now);
        message.setUpdatedAt(now);
        messagesMapper.insert(message);

        String preview = safeText.isEmpty() ? "分享了一个菜谱" : abbreviate(safeText);
        conversationsMapper.updateConversationLastMessage(conversationId, message.getId(), preview, now);
        increaseUnreadForOthers(conversationId, userId, now);
        markConversationRead(conversationId, userId, message.getId(), now);

        ChatMessageVo result = messagesMapper.selectMessageVoById(message.getId(), userId);
        if (result == null) throw new ServiceException("菜谱分享消息发送失败");
        return result;
    }

    /**
     * 发送菜谱分享消息（群聊）：保存消息并更新会话状态，返回 GroupChatMessageVo。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupChatMessageVo sendGroupRecipeShareMessage(Long userId, Long groupId, Long recipeId, String text)
    {
        if (userId == null) throw new ServiceException("用户未登录");
        userPenaltyGuardService.assertNotBanned(userId);
        userPenaltyGuardService.assertCanSendMessage(userId);
        Long conversationId = requireGroupConversationId(groupId);
        requireActiveMember(conversationId, userId);
        if (recipeId == null) throw new ServiceException("菜谱ID不能为空");

        String safeText = text == null ? "" : text.trim();
        Date now = new Date();

        CookMessages message = new CookMessages();
        message.setConversationId(conversationId);
        message.setSenderId(userId);
        message.setMessageType(MESSAGE_TYPE_SHARE);
        message.setContentJson(JSON.toJSONString(Map.of(
                "text", safeText,
                "share", Map.of("type", "recipe", "recipeId", recipeId))));
        message.setStatus(MESSAGE_STATUS_NORMAL);
        message.setCreatedAt(now);
        message.setUpdatedAt(now);
        messagesMapper.insert(message);

        String preview = safeText.isEmpty() ? "分享了一个菜谱" : abbreviate(safeText);
        conversationsMapper.updateConversationLastMessage(conversationId, message.getId(), preview, now);
        increaseUnreadForOthers(conversationId, userId, now);
        markConversationRead(conversationId, userId, message.getId(), now);

        List<GroupChatMessageVo> rows = messagesMapper.selectGroupMessages(groupId, conversationId, userId);
        for (GroupChatMessageVo row : rows)
        {
            if (message.getId().equals(row.getId())) return row;
        }
        throw new ServiceException("群菜谱分享消息发送失败");
    }

    /**
     * 创建群组：新建会话和群组记录，添加群主和初始成员
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public GroupDetailVo createGroup(String name, String icon, String color, String intro, String notice, List<Long> memberUserIds)
    {
        Long userId = requireUserId();
        String groupName = name == null ? "" : name.trim();
        if (groupName.isEmpty())
        {
            throw new ServiceException("群组名称不能为空");
        }
        if (groupName.length() > 50)
        {
            throw new ServiceException("群组名称不能超过50个字符");
        }

        Date now = new Date();
        CookConversations conversation = new CookConversations();
        conversation.setType(CONVERSATION_TYPE_GROUP);
        conversation.setCreatedAt(now);
        conversation.setUpdatedAt(now);
        conversationsMapper.insert(conversation);

        CookGroups group = new CookGroups();
        group.setGroupNo(generateGroupNo());
        group.setOwnerId(userId);
        group.setConversationId(conversation.getId());
        group.setName(groupName);
        group.setIcon(icon);
        group.setColor(color);
        group.setIntro(intro);
        group.setStatus(GROUP_STATUS_ACTIVE);
        group.setCreatedAt(now);
        group.setUpdatedAt(now);
        groupsMapper.insert(group);
        insertMember(conversation.getId(), userId, now, "owner");
        createInitialGroupNotice(group.getId(), userId, notice, now);
        addMembers(conversation.getId(), memberUserIds, userId, now);
        return getGroupDetail(group.getId());
    }

    // 生成群组编号 G20260001 格式（按年自增）
    private String generateGroupNo() {
        String prefix = "G" + Year.now();
        String maxNo = groupsMapper.selectObjs(new QueryWrapper<CookGroups>()
                .select("MAX(group_no)")
                .likeRight("group_no", prefix)).stream()
                .findFirst().map(Object::toString).orElse(null);
        int seq = maxNo != null ? Integer.parseInt(maxNo.substring(prefix.length())) + 1 : 1;
        return prefix + String.format("%04d", seq);
    }

    /**
     * 获取群组详情（含成员列表和最近5条公告）
     */
    @Override
    public GroupDetailVo getGroupDetail(Long groupId)
    {
        Long userId = requireUserId();
        GroupDetailVo detail = groupsMapper.selectGroupDetailById(groupId);
        if (detail == null || detail.getConversationId() == null)
        {
            throw new ServiceException("群组不存在");
        }
        requireActiveMember(detail.getConversationId(), userId);
        List<GroupMemberVo> members = conversationMembersMapper.selectGroupMembers(detail.getConversationId());
        detail.setMembers(members);
        List<CookGroupNotices> notices = groupNoticesMapper.selectList(
                new LambdaQueryWrapper<CookGroupNotices>()
                        .eq(CookGroupNotices::getGroupId, groupId)
                        .isNull(CookGroupNotices::getDeletedAt)
                        .orderByDesc(CookGroupNotices::getCreatedAt)
                        .last("LIMIT 5"));
        detail.setNotices(toNoticeVos(notices));
        return detail;
    }

    /**
     * 邀请群成员（仅群主或管理员可操作，且只能邀请互相关注的用户）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void inviteGroupMembers(Long groupId, List<Long> memberUserIds)
    {
        Long userId = requireUserId();
        if (memberUserIds == null || memberUserIds.isEmpty())
        {
            throw new ServiceException("邀请成员不能为空");
        }
        // 校验只能邀请互相关注的用户
        List<Long> mutualIds = followService.listMutualFollowing().stream()
                .map(vo -> vo.getUserId())
                .toList();
        for (Long mid : memberUserIds)
        {
            if (!mutualIds.contains(mid))
            {
                throw new ServiceException("只能邀请互相关注的用户");
            }
        }
        Long conversationId = requireGroupConversationId(groupId);
        if (!hasInvitePermission(conversationId, userId))
        {
            throw new ServiceException("仅群主或管理员可邀请成员");
        }
        addMembers(conversationId, memberUserIds, userId, new Date());
    }


    /**
     * 发布群公告（仅群主或管理员可操作）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createGroupNotice(Long groupId, String title, String content)
    {
        Long userId = requireUserId();
        Long conversationId = requireGroupConversationId(groupId);
        if (!hasInvitePermission(conversationId, userId))
        {
            throw new ServiceException("仅群主或管理员可发布公告");
        }
        CookConversationMembers member = selectActiveMember(conversationId, userId);

        Date now = new Date();
        CookGroupNotices notice = new CookGroupNotices();
        notice.setGroupId(groupId);
        notice.setTitle(title.trim());
        notice.setContent(content);
        notice.setPublisherId(userId);
        notice.setPublisherRole(member.getRole());
        notice.setCreatedAt(now);
        notice.setUpdatedAt(now);
        groupNoticesMapper.insert(notice);
    }

    /**
     * 退出群聊
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void leaveGroup(Long groupId)
    {
        Long userId = requireUserId();
        Long conversationId = requireGroupConversationId(groupId);
        selectActiveMember(conversationId, userId);

        // 群主退群直接解散
        CookGroups group = groupsMapper.selectById(groupId);
        if (group != null && userId.equals(group.getOwnerId()))
        {
            Date now = new Date();
            // 推送解散通知（在 DB 更新前获取成员列表）
            List<Long> memberUserIds = conversationMembersMapper.selectList(
                    new LambdaQueryWrapper<CookConversationMembers>()
                            .eq(CookConversationMembers::getConversationId, conversationId)
                            .select(CookConversationMembers::getUserId))
                    .stream().map(CookConversationMembers::getUserId).collect(Collectors.toList());
            operationAdminMapper.insertSysNotice("群组解散通知", "1",
                    "群组「" + group.getName() + "」已被群主解散。", "0",
                    SecurityUtils.getUsername(), now, groupId);
            groupsMapper.update(null, new LambdaUpdateWrapper<CookGroups>()
                    .eq(CookGroups::getId, groupId)
                    .set(CookGroups::getStatus, "dissolved")
                    .set(CookGroups::getUpdatedAt, now));
            conversationMembersMapper.update(null, new LambdaUpdateWrapper<CookConversationMembers>()
                    .eq(CookConversationMembers::getConversationId, conversationId)
                    .set(CookConversationMembers::getStatus, "removed")
                    .set(CookConversationMembers::getUpdatedAt, now));
            messagesMapper.update(null, new LambdaUpdateWrapper<CookMessages>()
                    .eq(CookMessages::getConversationId, conversationId)
                    .set(CookMessages::getDeletedAt, now)
                    .set(CookMessages::getUpdatedAt, now));
            try
            {
                chatWebSocketHandler.pushToUsers(memberUserIds, "group_dissolved",
                        Map.of("groupId", groupId, "groupName", group.getName()));
            }
            catch (IOException ignored)
            {
            }
            return;
        }

        conversationMembersMapper.update(null, new LambdaUpdateWrapper<CookConversationMembers>()
                .eq(CookConversationMembers::getConversationId, conversationId)
                .eq(CookConversationMembers::getUserId, userId)
                .eq(CookConversationMembers::getStatus, MEMBER_STATUS_NORMAL)
                .set(CookConversationMembers::getStatus, "left")
                .set(CookConversationMembers::getUpdatedAt, new Date()));
    }

    /**
     * 删除群公告（软删除，仅群主或管理员可操作）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroupNotice(Long groupId, Long noticeId)
    {
        Long userId = requireUserId();
        Long conversationId = requireGroupConversationId(groupId);
        if (!hasInvitePermission(conversationId, userId))
        {
            throw new ServiceException("仅群主或管理员可删除公告");
        }

        CookGroupNotices notice = groupNoticesMapper.selectById(noticeId);
        if (notice == null || !groupId.equals(notice.getGroupId()) || notice.getDeletedAt() != null)
        {
            throw new ServiceException("公告不存在");
        }
        notice.setDeletedAt(new Date());
        groupNoticesMapper.updateById(notice);
    }

    /**
     * 查询群公告列表（按时间倒序）
     */
    @Override
    public PageVo<GroupNoticeVo> listGroupNotices(Long groupId, Integer page, Integer pageSize)
    {
        requireUserId();
        requireGroupConversationId(groupId);
        startPage(page, pageSize);
        List<CookGroupNotices> rows = groupNoticesMapper.selectList(
                new LambdaQueryWrapper<CookGroupNotices>()
                        .eq(CookGroupNotices::getGroupId, groupId)
                        .isNull(CookGroupNotices::getDeletedAt)
                        .orderByDesc(CookGroupNotices::getCreatedAt));
        return toPage(toNoticeVos(rows), page, pageSize);
    }

    /**
     * 查询会话所有成员用户ID
     */
    @Override
    public List<Long> listConversationMemberUserIds(Long conversationId)
    {
        return selectConversationMemberUserIds(conversationId);
    }

    /**
     * 查询群组所有成员用户ID
     */
    @Override
    public List<Long> listGroupMemberUserIds(Long groupId)
    {
        Long conversationId = requireGroupConversationId(groupId);
        return selectConversationMemberUserIds(conversationId);
    }

    /**
     * 设置群管理员（仅群主可操作）
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setAdmin(Long groupId, Long targetUserId)
    {
        Long userId = requireUserId();
        if (targetUserId == null)
        {
            throw new ServiceException("目标用户ID不能为空");
        }
        if (userId.equals(targetUserId))
        {
            throw new ServiceException("不能设置自己为管理员");
        }

        Long conversationId = requireGroupConversationId(groupId);

        CookConversationMembers caller = selectActiveMember(conversationId, userId);
        if (caller == null || !"owner".equals(caller.getRole()))
        {
            throw new ServiceException("仅群主可设置管理员");
        }

        CookConversationMembers target = selectActiveMember(conversationId, targetUserId);
        if (target == null)
        {
            throw new ServiceException("目标用户不是群成员");
        }
        if ("admin".equals(target.getRole()))
        {
            throw new ServiceException("该用户已是管理员");
        }

        target.setRole("admin");
        target.setUpdatedAt(new Date());
        conversationMembersMapper.updateById(target);
    }

    /** 将群公告实体列表转换为 VO，填充发布人昵称 */
    private List<GroupNoticeVo> toNoticeVos(List<CookGroupNotices> entities)
    {
        if (entities == null || entities.isEmpty()) return Collections.emptyList();
        List<Long> userIds = entities.stream().map(CookGroupNotices::getPublisherId).distinct().collect(Collectors.toList());
        Map<Long, String> nameMap = usersMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(CookUsers::getId, CookUsers::getNickname, (a, b) -> a));
        return entities.stream().map(e -> {
            GroupNoticeVo vo = new GroupNoticeVo();
            vo.setId(e.getId());
            vo.setGroupId(e.getGroupId());
            vo.setTitle(e.getTitle());
            vo.setContent(e.getContent());
            vo.setPublisherId(e.getPublisherId());
            vo.setPublisherName(nameMap.get(e.getPublisherId()));
            vo.setPublisherRole(e.getPublisherRole());
            vo.setCreatedAt(e.getCreatedAt());
            return vo;
        }).collect(Collectors.toList());
    }

    /** 校验目标用户：非空、非自己、用户存在且未删除 */
    private void validateTargetUser(Long userId, Long targetUserId)
    {
        if (targetUserId == null)
        {
            throw new ServiceException("目标用户ID不能为空");
        }
        if (userId.equals(targetUserId))
        {
            throw new ServiceException("不能和自己聊天");
        }
        // 这里直接用 MyBatis-Plus 通用主键查询，少一层自定义 mapper。
        CookUsers targetUser = usersMapper.selectById(targetUserId);
        if (targetUser == null || targetUser.getDeletedAt() != null)
        {
            throw new ServiceException("目标用户不存在");
        }
    }

    /** 插入会话成员（默认角色 member） */
    private void insertMember(Long conversationId, Long userId, Date now)
    {
        insertMember(conversationId, userId, now, "member");
    }

    /** 插入会话成员（指定角色） */
    private void insertMember(Long conversationId, Long userId, Date now, String role)
    {
        CookConversationMembers member = new CookConversationMembers();
        member.setConversationId(conversationId);
        member.setUserId(userId);
        member.setRole(role);
        member.setStatus(MEMBER_STATUS_NORMAL);
        member.setUnreadCount(0);
        member.setIsMuted(0);
        member.setIsPinned(0);
        member.setJoinedAt(now);
        member.setCreatedAt(now);
        member.setUpdatedAt(now);
        conversationMembersMapper.insert(member);
    }

    private void createInitialGroupNotice(Long groupId, Long publisherId, String notice, Date now)
    {
        String content = notice == null ? "" : notice.trim();
        if (content.isEmpty())
        {
            return;
        }
        CookGroupNotices entity = new CookGroupNotices();
        entity.setGroupId(groupId);
        entity.setTitle("群公告");
        entity.setContent(content);
        entity.setPublisherId(publisherId);
        entity.setPublisherRole("owner");
        entity.setCreatedAt(now);
        entity.setUpdatedAt(now);
        groupNoticesMapper.insert(entity);
    }

    /** 批量添加群成员：跳过操作者、不存在的用户、已存在的成员 */
    private void addMembers(Long conversationId, List<Long> memberUserIds, Long operatorId, Date now)
    {
        if (memberUserIds == null || memberUserIds.isEmpty())
        {
            return;
        }
        for (Long memberUserId : memberUserIds)
        {
            if (memberUserId == null || memberUserId.equals(operatorId))
            {
                continue;
            }
            // 群成员合法性校验也直接走主键查询。
            CookUsers user = usersMapper.selectById(memberUserId);
            if (user == null || user.getDeletedAt() != null)
            {
                continue;
            }
            CookConversationMembers existing = selectMember(conversationId, memberUserId);
            if (existing != null)
            {
                if (MEMBER_STATUS_NORMAL.equals(existing.getStatus()))
                {
                    continue;
                }
                existing.setRole("member");
                existing.setStatus(MEMBER_STATUS_NORMAL);
                existing.setUnreadCount(0);
                existing.setJoinedAt(now);
                existing.setUpdatedAt(now);
                conversationMembersMapper.updateById(existing);
                continue;
            }
            insertMember(conversationId, memberUserId, now, "member");
        }
    }

    /** 校验当前用户是否为会话的活跃成员 */
    private void requireActiveMember(Long conversationId, Long userId)
    {
        if (conversationId == null)
        {
            throw new ServiceException("会话ID不能为空");
        }
        CookConversationMembers member = selectActiveMember(conversationId, userId);
        if (member == null)
        {
            throw new ServiceException("会话不存在或无权限访问");
        }
    }

    private CookConversationMembers selectActiveMember(Long conversationId, Long userId)
    {
        CookConversationMembers member = selectMember(conversationId, userId);
        return member != null && MEMBER_STATUS_NORMAL.equals(member.getStatus()) ? member : null;
    }

    private CookConversationMembers selectMember(Long conversationId, Long userId)
    {
        return conversationMembersMapper.selectOne(new LambdaQueryWrapper<CookConversationMembers>()
                .eq(CookConversationMembers::getConversationId, conversationId)
                .eq(CookConversationMembers::getUserId, userId)
                .last("LIMIT 1"));
    }

    private List<Long> selectConversationMemberUserIds(Long conversationId)
    {
        return conversationMembersMapper.selectList(new LambdaQueryWrapper<CookConversationMembers>()
                        .select(CookConversationMembers::getUserId)
                        .eq(CookConversationMembers::getConversationId, conversationId)
                        .eq(CookConversationMembers::getStatus, MEMBER_STATUS_NORMAL)
                        .orderByAsc(CookConversationMembers::getId))
                .stream()
                .map(CookConversationMembers::getUserId)
                .collect(Collectors.toList());
    }

    private boolean hasInvitePermission(Long conversationId, Long userId)
    {
        Long count = conversationMembersMapper.selectCount(new LambdaQueryWrapper<CookConversationMembers>()
                .eq(CookConversationMembers::getConversationId, conversationId)
                .eq(CookConversationMembers::getUserId, userId)
                .eq(CookConversationMembers::getStatus, MEMBER_STATUS_NORMAL)
                .in(CookConversationMembers::getRole, "owner", "admin"));
        return count != null && count > 0;
    }

    private int increaseUnreadForOthers(Long conversationId, Long senderId, Date updatedAt)
    {
        return conversationMembersMapper.update(null, new LambdaUpdateWrapper<CookConversationMembers>()
                .eq(CookConversationMembers::getConversationId, conversationId)
                .ne(CookConversationMembers::getUserId, senderId)
                .eq(CookConversationMembers::getStatus, MEMBER_STATUS_NORMAL)
                .setSql("unread_count = ifnull(unread_count, 0) + 1")
                .set(CookConversationMembers::getUpdatedAt, updatedAt));
    }

    private int markConversationRead(Long conversationId, Long userId, Long lastReadMessageId, Date updatedAt)
    {
        return conversationMembersMapper.update(null, new LambdaUpdateWrapper<CookConversationMembers>()
                .eq(CookConversationMembers::getConversationId, conversationId)
                .eq(CookConversationMembers::getUserId, userId)
                .eq(CookConversationMembers::getStatus, MEMBER_STATUS_NORMAL)
                .set(CookConversationMembers::getUnreadCount, 0)
                .set(CookConversationMembers::getLastReadMessageId, lastReadMessageId)
                .set(CookConversationMembers::getUpdatedAt, updatedAt));
    }

    /** 校验群组存在并返回其关联的会话ID */
    private Long requireGroupConversationId(Long groupId)
    {
        if (groupId == null)
        {
            throw new ServiceException("群组ID不能为空");
        }
        CookGroups group = groupsMapper.selectOne(new LambdaQueryWrapper<CookGroups>()
                .eq(CookGroups::getId, groupId)
                .in(CookGroups::getStatus, GROUP_STATUS_ACTIVE, GROUP_STATUS_WARN)
                .isNull(CookGroups::getDeletedAt)
                .last("LIMIT 1"));
        if (group == null || group.getConversationId() == null)
        {
            throw new ServiceException("群组不存在");
        }
        return group.getConversationId();
    }

    /** 获取当前登录用户ID，未登录则抛异常 */
    private Long requireUserId()
    {
        Long userId = SecurityUtils.getUserId();
        if (userId == null)
        {
            throw new ServiceException("用户未登录");
        }
        return userId;
    }

    /** 校验并规范化文本消息：去空、检查长度限制 */
    private String normalizeText(String content)
    {
        String text = content == null ? "" : content.trim();
        if (StringUtils.isBlank(text))
        {
            throw new ServiceException("消息内容不能为空");
        }
        if (text.length() > MAX_TEXT_LENGTH)
        {
            throw new ServiceException("消息内容不能超过" + MAX_TEXT_LENGTH + "个字符");
        }
        return text;
    }

    /** 规范化搜索关键词：去空，空字符串转 null */
    private String normalizeKeyword(String keyword)
    {
        if (keyword == null)
        {
            return null;
        }
        String trimmed = keyword.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    /** 截取消息预览文本（限制长度） */
    private String abbreviate(String text)
    {
        return text.length() <= PREVIEW_MAX_LENGTH ? text : text.substring(0, PREVIEW_MAX_LENGTH);
    }

    /** 启动 MyBatis 分页 */
    private void startPage(Integer page, Integer pageSize)
    {
        PageHelper.startPage(normalizePage(page), normalizePageSize(pageSize));
    }

    /** 规范化页码（默认第1页） */
    private int normalizePage(Integer page)
    {
        return page == null || page < 1 ? DEFAULT_PAGE : page;
    }

    /** 规范化每页条数（默认20，上限100） */
    private int normalizePageSize(Integer pageSize)
    {
        if (pageSize == null || pageSize < 1)
        {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, MAX_PAGE_SIZE);
    }

    /** 将分页查询结果封装为 PageVo */
    private <T> PageVo<T> toPage(List<T> rows, Integer page, Integer pageSize)
    {
        PageInfo<T> info = PageInfo.of(rows);
        return new PageVo<>(normalizePage(page), normalizePageSize(pageSize), info.getTotal(), rows);
    }

    /** 将日期转换为相对时间描述（刚刚/N分钟前/.../N年前） */
    private String toRelativeTime(Date time)
    {
        if (time == null)
        {
            return "";
        }
        Duration duration = Duration.between(time.toInstant(), new Date().toInstant());
        long seconds = Math.max(duration.getSeconds(), 0);
        if (seconds < 60)
        {
            return "刚刚";
        }
        long minutes = seconds / 60;
        if (minutes < 60)
        {
            return minutes + "分钟前";
        }
        long hours = minutes / 60;
        if (hours < 24)
        {
            return hours + "小时前";
        }
        long days = hours / 24;
        if (days < 30)
        {
            return days + "天前";
        }
        long months = days / 30;
        if (months < 12)
        {
            return months + "个月前";
        }
        long years = months / 12;
        return years + "年前";
    }
    private int zeroIfNull(Integer value)
    {
        return value == null ? 0 : value;
    }

    /** 构建消息 content_json：纯文本或文本+图片 */
    private String buildContentJson(String content, Long mediaId)
    {
        String text = content == null ? "" : content.trim();
        if (mediaId != null)
        {
            String mediaUrl = resolveMediaUrl(mediaId);
            Map<String, Object> json = new java.util.HashMap<>();
            if (!text.isEmpty()) json.put("text", text);
            json.put("mediaId", mediaId);
            if (mediaUrl != null) json.put("mediaUrl", mediaUrl);
            return JSON.toJSONString(json);
        }
        if (text.isEmpty())
        {
            throw new ServiceException("消息内容不能为空");
        }
        if (text.length() > MAX_TEXT_LENGTH)
        {
            throw new ServiceException("消息内容不能超过" + MAX_TEXT_LENGTH + "个字符");
        }
        return JSON.toJSONString(java.util.Map.of("text", text));
    }

    /** 生成消息预览（会话列表用） */
    private String buildPreview(String content, Long mediaId)
    {
        if (mediaId != null)
        {
            String text = content == null ? "" : content.trim();
            if (!text.isEmpty()) return abbreviate(text);
            return "[图片]";
        }
        return abbreviate(content == null ? "" : content.trim());
    }

    /** 根据 mediaId 查询图片访问地址，返回 null 表示无图片 */
    private String resolveMediaUrl(Long mediaId)
    {
        if (mediaId == null) return null;
        try
        {
            MediaAssetVo media = operationService.getMediaAsset(mediaId);
            return media != null ? media.getUrl() : null;
        }
        catch (Exception e)
        {
            return null;
        }
    }
}
