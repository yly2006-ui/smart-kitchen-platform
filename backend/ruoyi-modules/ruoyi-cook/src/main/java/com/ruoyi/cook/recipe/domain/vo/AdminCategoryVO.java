package com.ruoyi.cook.recipe.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "管理端分类VO")
public class AdminCategoryVO {

    @Schema(description = "分类ID")
    private Long id;

    @Schema(description = "分类编码")
    private String categoryCode;

    @Schema(description = "分类名称")
    private String name;

    @Schema(description = "图标(emoji)")
    private String icon;

    @Schema(description = "图标背景色")
    private String color;

    @Schema(description = "分类描述")
    private String description;

    @Schema(description = "分组编码")
    private String groupCode;

    @Schema(description = "排序号")
    private Integer sortNo;

    @Schema(description = "状态")
    private String status;

    @Schema(description = "菜谱数量")
    private Long recipeCount;
}
