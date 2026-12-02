package com.ruoyi.cook.message.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 消息未读汇总 VO
 */
@Data
@Schema(description = "消息未读汇总")
public class MessageUnreadSummaryVo
{
    @Schema(description = "私信未读总数")
    private Integer privateUnreadCount;

    @Schema(description = "群聊未读总数")
    private Integer groupUnreadCount;

    @Schema(description = "未读总数")
    private Integer totalUnreadCount;
}
