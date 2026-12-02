package com.ruoyi.cook.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 发布动态请求
 */
@Data
@Schema(description = "发布动态请求")
public class CreatePostRequest {

    @Schema(description = "动态文本内容")
    private String content;

    @Schema(description = "媒体资源ID列表")
    private List<Long> mediaIds;

    @Schema(description = "关联菜谱ID（可选）")
    private Long relatedRecipeId;

    @Schema(description = "话题标签列表（如['打卡', '减脂']）")
    private List<String> topics;

    @Schema(description = "位置名称（可选）")
    private String location;

    @Schema(description = "可见性：public-公开、friends-仅好友、private-私密，默认public")
    private String visibility = "public";
}