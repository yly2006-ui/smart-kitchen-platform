package com.ruoyi.cook.recipe.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@Schema(description = "菜谱审核列表VO")
public class CookRecipeReviewVO {

    @Schema(description = "菜谱ID")
    private Long id;

    @Schema(description = "菜谱编号")
    private String recipeNo;

    @Schema(description = "菜谱标题")
    private String title;

    @Schema(description = "封面图URL")
    private String coverUrl;

    @Schema(description = "作者ID")
    private Long authorId;

    @Schema(description = "作者昵称")
    private String authorName;

    @Schema(description = "作者头像URL")
    private String authorAvatar;

    @Schema(description = "分类编码")
    private String categoryCode;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "分类颜色")
    private String categoryColor;

    @Schema(description = "分类图标(emoji)")
    private String categoryIcon;

    @Schema(description = "难度：easy-简单，medium-中等，hard-困难")
    private String difficulty;

    @Schema(description = "审核状态：draft-草稿，pending-待审，published-通过，rejected-驳回")
    private String reviewStatus;

    @Schema(description = "驳回原因")
    private String rejectReason;

    @Schema(description = "补充说明")
    private String supplementaryNote;

    @Schema(description = "是否有视频")
    private Boolean hasVideo;

    @Schema(description = "步骤数量")
    private Integer stepCount;

    @Schema(description = "创建时间/提交时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;
}
