package com.ruoyi.cook.message.vo;

import java.util.Date;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 通知列表项 VO - 消息中心通知的展示对象
 */
@Data
@Schema(description = "通知列表项")
public class NoticeItemVo
{
    @Schema(description = "通知ID")
    private Long noticeId;

    @Schema(description = "通知类型")
    private String noticeType;

    @Schema(description = "通知标题")
    private String noticeTitle;

    @Schema(description = "通知内容")
    private String noticeContent;

    @Schema(description = "发布时间")
    private Date createTime;

    @Schema(description = "相对时间")
    private String relativeTime;

    @Schema(description = "是否已读")
    private Boolean read;

    @Schema(description = "关联群组ID（仅群事件通知有值）")
    private Long groupId;

    @Schema(description = "关联群组名称")
    private String groupName;

    @Schema(description = "关联群组图标")
    private String groupIcon;

    @Schema(description = "关联群组颜色")
    private String groupColor;
}
