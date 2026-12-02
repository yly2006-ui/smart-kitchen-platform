package com.ruoyi.cook.message.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 群聊列表项 VO - 消息中心群聊列表的展示对象
 */
@Data
@Schema(description = "群聊列表项")
public class GroupConversationItemVo
{
    @Schema(description = "群组ID")
    private Long groupId;

    @Schema(description = "会话ID")
    private Long conversationId;

    @Schema(description = "群组头像图标（emoji）")
    private String groupIcon;

    @Schema(description = "群组头像背景色（hex）")
    private String groupColor;

    @Schema(description = "群组名称")
    private String groupName;

    @Schema(description = "最后消息内容")
    private String lastMessagePreview;

    @Schema(description = "最后消息发送者ID")
    private Long lastMessageSenderId;

    @Schema(description = "最后消息发送者昵称")
    private String lastMessageSenderNickname;

    @Schema(description = "最后消息发送者头像")
    private String lastMessageSenderAvatarUrl;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "最后消息时间")
    private Date lastMessageAt;

    @Schema(description = "相对时间")
    private String relativeTime;

    @Schema(description = "未读数")
    private Integer unreadCount;
}
