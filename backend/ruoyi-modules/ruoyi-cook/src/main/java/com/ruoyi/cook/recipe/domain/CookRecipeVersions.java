package com.ruoyi.cook.recipe.domain;

import java.util.Date;
import java.util.List;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import com.ruoyi.cook.recipe.domain.model.Ingredient;
import com.ruoyi.cook.recipe.domain.model.Step;
import com.ruoyi.cook.recipe.domain.model.Tip;
import com.ruoyi.cook.recipe.domain.model.VideoInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 菜谱版本表，存菜谱的具体内容（标题/食材/步骤/视频等）
 * 主表 cook_recipes 只存状态/计数，内容全部在版本表
 */
@Data
@TableName(value = "cook_recipe_versions", autoResultMap = true)
public class CookRecipeVersions implements java.io.Serializable
{
    private static final long serialVersionUID = 1L;

    @Schema(description = "版本ID")
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "菜谱ID")
    @Excel(name = "recipe_id", cellType = ColumnType.NUMERIC)
    private Long recipeId;

    @Schema(description = "作者ID")
    @Excel(name = "author_id", cellType = ColumnType.NUMERIC)
    private Long authorId;

    @Schema(description = "版本号，从1递增")
    @Excel(name = "version_no", cellType = ColumnType.NUMERIC)
    private Integer versionNo;

    @Schema(description = "菜谱标题")
    @Excel(name = "title")
    private String title;

    @Schema(description = "封面媒体ID，关联cook_media_assets")
    @Excel(name = "cover_media_id", cellType = ColumnType.NUMERIC)
    private Long coverMediaId;

    @Schema(description = "菜谱简介")
    @Excel(name = "intro")
    private String intro;

    @Schema(description = "难度：easy-简单，medium-中等，hard-困难")
    @Excel(name = "difficulty")
    private String difficulty;

    @Schema(description = "烹饪时间，如 30min、1.5h")
    @Excel(name = "cook_time")
    private String cookTime;

    @Schema(description = "份量，如 2-3人份")
    @Excel(name = "serving")
    private String serving;

    @Schema(description = "食材清单")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Ingredient> ingredientsJson;

    @Schema(description = "步骤")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Step> stepsJson;

    @Schema(description = "小贴士JSON")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<Tip> tipsJson;

    @Schema(description = "视频信息（url/cover/duration）")
    @TableField(typeHandler = JacksonTypeHandler.class)
    private VideoInfo videoJson;

    @Schema(description = "状态：draft-草稿，published-已发布，archived-归档")
    @Excel(name = "status")
    private String status;

    @Schema(description = "驳回原因")
    @Excel(name = "reject_reason")
    private String rejectReason;

    @Schema(description = "补充说明")
    @Excel(name = "supplementary_note")
    private String supplementaryNote;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "updated_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @Schema(description = "删除时间（软删除）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "deleted_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date deletedAt;

}
