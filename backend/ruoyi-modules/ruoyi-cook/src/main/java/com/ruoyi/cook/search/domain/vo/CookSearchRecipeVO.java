package com.ruoyi.cook.search.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 搜索菜谱结果 VO — 展示菜谱摘要信息
 */
@Data
@Schema(description = "搜索菜谱结果VO")
public class CookSearchRecipeVO {

    /** 菜谱 ID */
    @Schema(description = "菜谱ID")
    private Long id;

    /** 菜谱标题 */
    @Schema(description = "菜谱标题")
    private String title;

    /** 封面图 URL（纯数字时为 mediaId，由 service 回填） */
    @Schema(description = "封面图URL")
    private String coverUrl;

    /** 简介 */
    @Schema(description = "简介")
    private String intro;

    /** 难度：easy-简单，medium-中等，hard-困难 */
    @Schema(description = "难度：easy-简单，medium-中等，hard-困难")
    private String difficulty;

    /** 烹饪时间 */
    @Schema(description = "烹饪时间")
    private String cookTime;

    /** 点赞数 */
    @Schema(description = "点赞数")
    private Integer likeCount;

    /** 当前用户是否已点赞 */
    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;
}
