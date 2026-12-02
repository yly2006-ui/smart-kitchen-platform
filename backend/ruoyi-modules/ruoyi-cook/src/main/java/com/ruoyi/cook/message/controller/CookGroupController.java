package com.ruoyi.cook.message.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresLogin;
import com.ruoyi.cook.common.domain.vo.PageVo;
import com.ruoyi.cook.message.dto.GroupCreateRequest;
import com.ruoyi.cook.message.dto.GroupInviteRequest;
import com.ruoyi.cook.message.dto.GroupNoticeCreateRequest;
import com.ruoyi.cook.message.service.IChatService;
import com.ruoyi.cook.message.vo.GroupDetailVo;
import com.ruoyi.cook.message.vo.GroupNoticeVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "用户端群组", description = "新建群组、邀请成员、群详情")
@RequiresLogin
@RestController
@RequestMapping("/api/v1/groups")
public class CookGroupController
{
    /** 聊天服务 */
    @Autowired
    private IChatService chatService;

    @Operation(summary = "新建群组")
    @PostMapping
    public R<GroupDetailVo> create(@Valid @RequestBody GroupCreateRequest request)
    {
        return R.ok(chatService.createGroup(request.getName(), request.getIcon(), request.getColor(), request.getIntro(),
                request.getNotice(), request.getMemberUserIds()));
    }

    @Operation(summary = "群组详情")
    @GetMapping("/{groupId}")
    public R<GroupDetailVo> detail(@Parameter(description = "群组ID") @PathVariable Long groupId)
    {
        return R.ok(chatService.getGroupDetail(groupId));
    }

    @Operation(summary = "邀请群成员")
    @PostMapping("/{groupId}/invite")
    public R<?> invite(@Parameter(description = "群组ID") @PathVariable Long groupId,
            @Valid @RequestBody GroupInviteRequest request)
    {
        chatService.inviteGroupMembers(groupId, request.getMemberUserIds());
        return R.ok();
    }

    @Operation(summary = "退出群聊")
    @DeleteMapping("/{groupId}/members/me")
    public R<?> leave(@Parameter(description = "群组ID") @PathVariable Long groupId)
    {
        chatService.leaveGroup(groupId);
        return R.ok();
    }

    @Operation(summary = "发布群公告")
    @PostMapping("/{groupId}/notices")
    public R<?> createNotice(@Parameter(description = "群组ID") @PathVariable Long groupId,
            @Valid @RequestBody GroupNoticeCreateRequest request)
    {
        chatService.createGroupNotice(groupId, request.getTitle(), request.getContent());
        return R.ok();
    }

    @Operation(summary = "群公告列表")
    @GetMapping("/{groupId}/notices")
    public R<PageVo<GroupNoticeVo>> listNotices(@Parameter(description = "群组ID") @PathVariable Long groupId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize)
    {
        return R.ok(chatService.listGroupNotices(groupId, page, pageSize));
    }

    @Operation(summary = "删除群公告")
    @DeleteMapping("/{groupId}/notices/{noticeId}")
    public R<?> deleteNotice(@Parameter(description = "群组ID") @PathVariable Long groupId,
            @Parameter(description = "公告ID") @PathVariable Long noticeId)
    {
        chatService.deleteGroupNotice(groupId, noticeId);
        return R.ok();
    }
}
