package com.ruoyi.cook.recipe.domain.vo;

import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.cook.recipe.domain.model.Ingredient;
import com.ruoyi.cook.recipe.domain.model.Step;
import com.ruoyi.cook.recipe.domain.model.Tip;
import com.ruoyi.cook.recipe.domain.model.VideoInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "菜谱详情VO")
public class CookRecipeAdminDetailVO {

    @Schema(description = "菜谱ID")
    private Long id;

    @Schema(description = "菜谱编号")
    private String recipeNo;

    @Schema(description = "作者ID")
    private Long authorId;

    @Schema(description = "作者昵称")
    private String authorName;

    @Schema(description = "作者头像URL")
    private String authorAvatarUrl;

    @Schema(description = "当前版本ID")
    private Long currentVersionId;

    @Schema(description = "版本号")
    private Integer versionNo;

    @Schema(description = "分类编码")
    private String categoryCode;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "分类颜色")
    private String categoryColor;

    @Schema(description = "分类图标(emoji)")
    private String categoryIcon;

    @Schema(description = "菜谱标题")
    private String title;

    @Schema(description = "封面媒体ID")
    private Long coverMediaId;

    @Schema(description = "封面图URL")
    private String coverUrl;

    @Schema(description = "菜谱简介")
    private String intro;

    @Schema(description = "难度：easy/medium/hard")
    private String difficulty;

    @Schema(description = "烹饪时间")
    private String cookTime;

    @Schema(description = "份量")
    private String serving;

    @Schema(description = "食材清单")
    private List<Ingredient> ingredientsJson;

    @Schema(description = "步骤")
    private List<Step> stepsJson;

    @Schema(description = "小贴士JSON")
    private List<Tip> tipsJson;

    @Schema(description = "视频信息")
    private VideoInfo videoJson;

    @Schema(description = "审核状态")
    private String reviewStatus;

    @Schema(description = "发布状态")
    private String publishStatus;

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

    @Schema(description = "当前用户是否已关注作者")
    private Boolean isFollowed;

    @Schema(description = "评论数")
    private Integer commentCount;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updatedAt;
}
