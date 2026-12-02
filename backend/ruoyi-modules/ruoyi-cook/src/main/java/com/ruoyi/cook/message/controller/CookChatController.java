package com.ruoyi.cook.message.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresLogin;
import com.ruoyi.cook.common.domain.vo.PageVo;
import com.ruoyi.cook.message.dto.ChatConversationCreateRequest;
import com.ruoyi.cook.message.dto.ChatReadRequest;
import com.ruoyi.cook.message.service.IChatService;
import com.ruoyi.cook.message.vo.ChatConversationVo;
import com.ruoyi.cook.message.vo.ChatMessageVo;
import com.ruoyi.cook.message.vo.GroupConversationItemVo;
import com.ruoyi.cook.message.vo.GroupChatRoomVo;
import com.ruoyi.cook.message.vo.MessageUnreadSummaryVo;
import com.ruoyi.cook.message.vo.MessageSearchResultVo;
import com.ruoyi.cook.message.vo.NoticeItemVo;
import com.ruoyi.cook.message.vo.PrivateConversationItemVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户端聊天", description = "消息中心、私信、群聊")
@RequiresLogin
@RestController
@RequestMapping("/api/v1/messages")
public class CookChatController
{
    @Autowired
    private IChatService chatService;

    @Operation(summary = "创建或获取单聊会话")
    @PostMapping("/conversations/single")
    public R<ChatConversationVo> createSingleConversation(@Valid @RequestBody ChatConversationCreateRequest request)
    {
        return R.ok(chatService.createSingleConversation(request.getTargetUserId()));
    }

    @Operation(summary = "消息中心-私信列表")
    @GetMapping("/private")
    public R<PageVo<PrivateConversationItemVo>> listPrivateConversations(
            @Parameter(description = "页码") @RequestParam(required = false) Integer page,
            @Parameter(description = "每页数量") @RequestParam(required = false) Integer pageSize)
    {
        return R.ok(chatService.listPrivateConversations(page, pageSize));
    }

    @Operation(summary = "消息中心-群聊列表")
    @GetMapping("/groups")
    public R<PageVo<GroupConversationItemVo>> listGroupConversations(
            @Parameter(description = "页码") @RequestParam(required = false) Integer page,
            @Parameter(description = "每页数量") @RequestParam(required = false) Integer pageSize)
    {
        return R.ok(chatService.listGroupConversations(page, pageSize));
    }

    @Operation(summary = "消息未读汇总")
    @GetMapping("/unread-summary")
    public R<MessageUnreadSummaryVo> unreadSummary()
    {
        return R.ok(chatService.getUnreadSummary());
    }

    @Operation(summary = "消息中心-通知列表")
    @GetMapping("/notices")
    public R<PageVo<NoticeItemVo>> listNoticeConversations(
            @Parameter(description = "页码") @RequestParam(required = false) Integer page,
            @Parameter(description = "每页数量") @RequestParam(required = false) Integer pageSize)
    {
        return R.ok(chatService.listNotices(page, pageSize));
    }

    @Operation(summary = "消息中心统一搜索")
    @GetMapping("/search")
    public R<MessageSearchResultVo> searchConversations(
            @Parameter(description = "关键词（联系人/群组）") @RequestParam(required = false) String keyword,
            @Parameter(description = "场景：private/group/all") @RequestParam(required = false) String scene,
            @Parameter(description = "页码") @RequestParam(required = false) Integer page,
            @Parameter(description = "每页数量") @RequestParam(required = false) Integer pageSize)
    {
        return R.ok(chatService.searchConversations(keyword, scene, page, pageSize));
    }

    @Operation(summary = "私信消息列表")
    @GetMapping("/conversations/{conversationId}/messages")
    public R<PageVo<ChatMessageVo>> listMessages(
            @Parameter(description = "会话ID") @PathVariable Long conversationId,
            @Parameter(description = "页码") @RequestParam(required = false) Integer page,
            @Parameter(description = "每页数量") @RequestParam(required = false) Integer pageSize)
    {
        return R.ok(chatService.listMessages(conversationId, page, pageSize));
    }

    @Operation(summary = "群聊详情（群信息 + 消息列表）")
    @GetMapping("/groups/{groupId}/messages")
    public R<GroupChatRoomVo> listGroupMessages(
            @Parameter(description = "群组ID") @PathVariable Long groupId,
            @Parameter(description = "页码") @RequestParam(required = false) Integer page,
            @Parameter(description = "每页数量") @RequestParam(required = false) Integer pageSize)
    {
        return R.ok(chatService.listGroupMessages(groupId, page, pageSize));
    }

    @Operation(summary = "设置群管理员（仅群主）")
    @PostMapping("/groups/{groupId}/admins/{userId}")
    public R<Void> setAdmin(@Parameter(description = "群组ID") @PathVariable Long groupId,
            @Parameter(description = "目标用户ID") @PathVariable Long userId)
    {
        chatService.setAdmin(groupId, userId);
        return R.ok();
    }

    /*
    @Operation(summary = "会话已读")
    @PostMapping("/conversations/{conversationId}/read")
    public R<?> markRead(@Parameter(description = "会话ID") @PathVariable Long conversationId,
            @Valid @RequestBody ChatReadRequest request)
    {
        chatService.markRead(conversationId, request.getLastReadMessageId());
        return R.ok();
    }
    */

}
