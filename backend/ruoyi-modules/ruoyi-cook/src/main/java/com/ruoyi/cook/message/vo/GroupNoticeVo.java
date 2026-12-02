package com.ruoyi.cook.message.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 群公告 VO - 群公告的展示对象
 */
@Data
@Schema(description = "群公告VO")
public class GroupNoticeVo
{
    @Schema(description = "公告ID")
    private Long id;

    @Schema(description = "群组ID")
    private Long groupId;

    @Schema(description = "公告标题")
    private String title;

    @Schema(description = "公告内容")
    private String content;

    @Schema(description = "发布人ID")
    private Long publisherId;

    @Schema(description = "发布人昵称")
    private String publisherName;

    @Schema(description = "发布人角色：owner-群主 admin-管理员")
    private String publisherRole;

    @Schema(description = "发布时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;
}
