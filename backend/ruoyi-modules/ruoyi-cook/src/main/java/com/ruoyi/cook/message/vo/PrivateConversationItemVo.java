package com.ruoyi.cook.message.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 私信列表项 VO - 消息中心私信列表的展示对象
 */
@Data
@Schema(description = "私信列表项")
public class PrivateConversationItemVo
{
    @Schema(description = "会话ID")
    private Long conversationId;

    @Schema(description = "对方用户ID")
    private Long targetUserId;

    @Schema(description = "对方头像")
    private String targetAvatarUrl;

    @Schema(description = "对方头像ID")
    private Long targetAvatarId;

    @Schema(description = "对方昵称")
    private String targetNickname;

    @Schema(description = "最后消息内容")
    private String lastMessagePreview;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "最后消息时间")
    private Date lastMessageAt;

    @Schema(description = "相对时间")
    private String relativeTime;

    @Schema(description = "未读数")
    private Integer unreadCount;

    @Schema(description = "对方是否在线")
    private Boolean isOnline;
}
