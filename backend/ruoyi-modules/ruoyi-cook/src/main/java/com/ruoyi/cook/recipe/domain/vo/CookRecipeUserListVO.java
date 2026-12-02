package com.ruoyi.cook.recipe.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@Schema(description = "用户端菜谱列表VO")
public class CookRecipeUserListVO {

    @Schema(description = "菜谱ID")
    private Long id;

    @Schema(description = "菜谱标题")
    private String title;

    @Schema(description = "封面图URL")
    private String coverUrl;

    @Schema(description = "难度：easy-简单，medium-中等，hard-困难")
    private String difficulty;

    @Schema(description = "难度中文名：简单/中等/困难")
    private String difficultyName;

    @Schema(description = "烹饪时间")
    private String cookTime;

    @Schema(description = "审核状态：draft-草稿，pending-待审，published-通过，rejected-驳回")
    private String reviewStatus;

    @Schema(description = "驳回原因")
    private String rejectReason;

    @Schema(description = "补充说明")
    private String supplementaryNote;

    @Schema(description = "点赞数")
    private Integer likeCount;

    @Schema(description = "收藏数")
    private Integer favoriteCount;

    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;

    @Schema(description = "当前用户是否已收藏")
    private Boolean isFavorited;

    @Schema(description = "分类编码")
    private String categoryCode;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "分类颜色")
    private String categoryColor;

    @Schema(description = "分类图标(emoji)")
    private String categoryIcon;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;
}
