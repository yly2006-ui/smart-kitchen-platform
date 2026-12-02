package com.ruoyi.cook.recipe.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "菜谱分类VO")
public class CookCategoryVO {

    @Schema(description = "分类编码")
    private String categoryCode;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "分组编码：chinese-中华菜系，scene-场景分类，more-更多分类")
    private String groupCode;

    @Schema(description = "分组名称")
    private String groupName;

    @Schema(description = "图标")
    private String icon;

    @Schema(description = "图标背景色")
    private String color;

    @Schema(description = "菜谱数量")
    private Long recipeCount;
}
