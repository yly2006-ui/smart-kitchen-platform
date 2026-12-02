package com.ruoyi.cook.recipe.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.util.Date;

@Data
@TableName("cook_categories")
@Schema(description = "菜谱分类")
public class CookCategories {

    @Schema(description = "分类ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "分类编码")
    @NotBlank(message = "分类编码不能为空")
    private String categoryCode;

    @Schema(description = "分类名称")
    @NotBlank(message = "分类名称不能为空")
    private String name;

    @Schema(description = "图标(emoji)")
    private String icon;

    @Schema(description = "图标背景色")
    private String color;

    @Schema(description = "分类描述")
    private String description;

    @Schema(description = "分组编码：chinese-中华菜系，scene-场景分类，more-更多分类")
    @NotBlank(message = "分类分组不能为空")
    private String groupCode;

    @Schema(description = "排序号")
    private Integer sortNo;

    @Schema(description = "状态：enabled-启用，disabled-禁用")
    @NotBlank(message = "分类状态不能为空")
    private String status;

    @Schema(description = "创建时间")
    private Date createdAt;

    @Schema(description = "更新时间")
    private Date updatedAt;

    @Schema(description = "删除时间（软删除）")
    private Date deletedAt;
}
