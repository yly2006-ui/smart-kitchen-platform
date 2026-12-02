package com.ruoyi.cook.operation.domain.vo;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class CookBannerListVO
{
    @Schema(description = "轮播图ID")
    private Long id;

    @Schema(description = "图片URL")
    private String imageUrl;

    @Schema(description = "图片媒体资源ID")
   private Long imageMediaId;

    @Schema(description = "标题")
    private String title;

    @Schema(description = "简介/副标题")
    private String subtitle;

    @Schema(description = "排序号，数字越小越靠前")
    private Integer sortNo;

    @Schema(description = "状态：offline-下架，online-上架", allowableValues = {"offline", "online"})
    private String status;

    @Schema(description = "跳转类型：recipe-菜谱详情，category-菜谱分类，topic-菜谱专题，ai-AI营养师，community-社区广场，link-外部链接",
            allowableValues = {"recipe", "category", "topic", "ai", "community", "link"})
    private String jumpType;

    @Schema(description = "跳转目标")
    private String jumpTarget;

    @Schema(description = "跳转目标显示名称（菜谱名/分类名/URL等）")
    private String jumpName;

    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startAt;

    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endAt;

    @Schema(description = "曝光次数")
    private Integer exposureCount;

    @Schema(description = "点击次数")
    private Integer clickCount;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updatedAt;
}
