package com.ruoyi.cook.message.vo;

import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 群组详情 VO - 包含群信息、成员列表、公告列表
 */
@Data
@Schema(description = "群组详情")
public class GroupDetailVo
{
    @Schema(description = "群组ID")
    private Long groupId;

    @Schema(description = "群组编号（同群组ID）")
    private String groupNo;

    @Schema(description = "会话ID")
    private Long conversationId;

    @Schema(description = "群名称")
    private String name;

    @Schema(description = "群头像图标（emoji）")
    private String icon;

    @Schema(description = "群头像背景色（hex）")
    private String color;

    @Schema(description = "群主ID")
    private Long ownerId;

    @Schema(description = "群主昵称")
    private String ownerNickname;

    @Schema(description = "群状态")
    private String status;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "成员数")
    private Long memberCount;

    @Schema(description = "消息总数")
    private Long messageCount;

    @Schema(description = "最新群公告内容")
    private String notice;

    @Schema(description = "群成员列表（群主、管理员、成员）")
    private List<GroupMemberVo> members;

    @Schema(description = "群公告列表（最新5条）")
    private List<GroupNoticeVo> notices;
}
