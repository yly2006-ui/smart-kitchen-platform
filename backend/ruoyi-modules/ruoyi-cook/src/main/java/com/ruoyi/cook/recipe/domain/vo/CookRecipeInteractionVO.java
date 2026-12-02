package com.ruoyi.cook.recipe.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@Schema(description = "我的点赞/收藏菜谱VO")
public class CookRecipeInteractionVO {

    @Schema(description = "菜谱ID")
    private Long id;

    @Schema(description = "菜谱标题")
    private String title;

    @Schema(description = "封面图URL")
    private String coverUrl;

    @Schema(description = "简介")
    private String intro;

    @Schema(description = "作者ID")
    private Long authorId;

    @Schema(description = "作者昵称")
    private String authorName;

    @Schema(description = "分类编码")
    private String categoryCode;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "分类颜色")
    private String categoryColor;

    @Schema(description = "分类图标(emoji)")
    private String categoryIcon;

    @Schema(description = "互动时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date interactionTime;
}
