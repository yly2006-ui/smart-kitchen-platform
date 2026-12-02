package com.ruoyi.cook.message.vo;

import java.util.Date;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 聊天会话 VO - 用户会话列表的展示对象
 */
@Data
@Schema(description = "聊天会话")
public class ChatConversationVo
{
    @Schema(description = "会话ID")
    private Long id;

    @Schema(description = "会话类型")
    private String type;

    @Schema(description = "目标用户ID")
    private Long targetUserId;

    @Schema(description = "目标用户昵称")
    private String targetNickname;

    @Schema(description = "目标用户头像")
    private String targetAvatarUrl;

    @Schema(description = "最后一条消息ID")
    private Long lastMessageId;

    @Schema(description = "最后一条消息预览")
    private String lastMessagePreview;

    @Schema(description = "最后消息时间")
    private Date lastMessageAt;

    @Schema(description = "相对时间")
    private String relativeTime;

    @Schema(description = "未读数")
    private Integer unreadCount;

    @Schema(description = "是否免打扰")
    private Integer isMuted;

    @Schema(description = "是否置顶")
    private Integer isPinned;

    @Schema(description = "最后已读消息ID")
    private Long lastReadMessageId;
}
