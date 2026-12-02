package com.ruoyi.cook.recipe.domain;

import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 菜谱主表对象 cook_recipes

 * @author ruoyi
 */
@Data
@TableName("cook_recipes")
public class CookRecipes implements java.io.Serializable
{
    private static final long serialVersionUID = 1L;

    @Schema(description = "菜谱ID")
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "菜谱编号(R20260001...)")
    private String recipeNo;

    @Schema(description = "作者ID")
    @Excel(name = "author_id", cellType = ColumnType.NUMERIC)
    private Long authorId;

    @Schema(description = "当前版本ID，关联cook_recipe_versions")
    @Excel(name = "current_version_id", cellType = ColumnType.NUMERIC)
    private Long currentVersionId;

    @Schema(description = "分类编码：sichuan-川菜，cantonese-粤菜，baking-烘焙，lowfat-减脂，homecook-家常菜，seafood-海鲜，dessert-甜品，soup-汤品，fast-快手菜")
    @Excel(name = "category_code")
    private String categoryCode;

    @Schema(description = "审核状态：draft-草稿，pending-待审，published-通过，rejected-驳回")
    @Excel(name = "review_status")
    private String reviewStatus;

    @Schema(description = "发布状态：offline-下架，online-已上架")
    @Excel(name = "publish_status")
    private String publishStatus;

    @Schema(description = "点赞数")
    @Excel(name = "like_count", cellType = ColumnType.NUMERIC)
    private Integer likeCount;

    @Schema(description = "收藏数")
    @Excel(name = "favorite_count", cellType = ColumnType.NUMERIC)
    private Integer favoriteCount;

    @Schema(description = "评论数")
    @Excel(name = "comment_count", cellType = ColumnType.NUMERIC)
    private Integer commentCount;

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
