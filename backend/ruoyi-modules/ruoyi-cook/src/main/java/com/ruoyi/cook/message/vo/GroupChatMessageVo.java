package com.ruoyi.cook.message.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 群聊消息 VO - 群聊消息的展示对象
 */
@Data
@Schema(description = "群聊消息")
public class GroupChatMessageVo
{
    @Schema(description = "消息ID")
    private Long id;

    @Schema(description = "群组ID")
    private Long groupId;

    @Schema(description = "群组名称")
    private String groupName;

    @Schema(description = "发送者ID")
    private Long senderId;

    @Schema(description = "发送者昵称")
    private String senderNickname;

    @Schema(description = "发送者头像")
    private String senderAvatarUrl;

    @Schema(description = "消息类型")
    private String messageType;

    @Schema(description = "文本内容")
    private String text;

    @Schema(description = "图片URL（有值时为图片消息）")
    private String mediaUrl;

    @Schema(description = "分享的动态ID（messageType=share 时有效）")
    private Long postId;

    @Schema(description = "分享的菜谱ID（messageType=share 时有效）")
    private Long recipeId;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "发送时间")
    private Date createdAt;

    @Schema(description = "是否自己发送")
    private Boolean isSelf;
}
