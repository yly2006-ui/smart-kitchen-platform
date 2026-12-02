package com.ruoyi.cook.message.vo;

import com.ruoyi.cook.common.domain.vo.PageVo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "群聊页聚合返回")
public class GroupChatRoomVo
{
    @Schema(description = "群组ID")
    private Long groupId;

    @Schema(description = "群名称")
    private String groupName;

    @Schema(description = "总人数")
    private Long memberCount;

    @Schema(description = "最新群公告内容")
    private String notice;

    @Schema(description = "最新群公告")
    private GroupNoticeVo latestNotice;

    @Schema(description = "消息分页")
    private PageVo<GroupChatMessageVo> messages;
}
