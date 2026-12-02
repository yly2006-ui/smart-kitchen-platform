package com.ruoyi.cook.operation.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

@Data
@Schema(description = "新增轮播图请求参数")
public class CookBannerAddDTO
{
    @Schema(description = "轮播图标题，如：冬季暖身汤品专题", required = true, example = "冬季暖身汤品专题")
    @NotBlank(message = "轮播图标题不能为空")
    private String title;

    @Schema(description = "描述文案，展示在图片下方", example = "滋补暖身，一锅搞定")
    private String subtitle;

    @Schema(description = "图片媒体ID。上传流程：先调媒体模块文件上传接口上传图片获取mediaId，再传此字段。不传则无图片")
    private Long imageMediaId;

    @Schema(description = "跳转类型：recipe-菜谱详情，category-菜谱分类，topic-菜谱专题，ai-AI营养师，community-社区广场，link-外部链接",
            required = true, allowableValues = {"recipe", "category", "topic", "ai", "community", "link"})
    @NotBlank(message = "跳转类型不能为空")
    @Pattern(regexp = "recipe|category|topic|ai|community|link", message = "跳转类型值无效，仅支持 recipe/category/topic/ai/community/link")
    private String jumpType;

    @Schema(description = "跳转目标，菜谱详情时填菜谱ID，外部链接时填完整URL", example = "12345")
    private String jumpTarget;

    @Schema(description = "排序号，数字越小越靠前，范围1-8", example = "5")
    @Min(value = 1, message = "排序号最小为1")
    @Max(value = 8, message = "排序号最大为8")
    private Integer sortNo;

    @Schema(description = "状态：offline-下架，online-上架", allowableValues = {"offline", "online"})
    @Pattern(regexp = "offline|online", message = "状态值无效，仅支持 offline-下架 online-上架")
    private String status;

    @Schema(description = "轮播开始时间", example = "2025-01-01 00:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date startAt;

    @Schema(description = "轮播结束时间", example = "2025-12-31 23:59:59")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date endAt;
}
