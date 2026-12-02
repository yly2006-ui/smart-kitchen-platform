package com.ruoyi.cook.community.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "动态VO")
public class CookPostVO {
    @Schema(description = "动态ID")
    private Long id;
    @Schema(description = "用户ID")
    private Long userId;
    @Schema(description = "用户昵称")
    private String userNickname;
    @Schema(description = "用户头像")
    private String userAvatar;
    @Schema(description = "内容")
    private String content;
    @Schema(description = "媒体资源JSON")
    private String mediaIdsJson;
    @Schema(description = "媒体资源URL列表（后端已解析）")
    private List<String> mediaUrls;
    @Schema(description = "关联菜谱标题")
    private String recipeTitle;
    @Schema(description = "关联菜谱封面")
    private String recipeCover;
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
    @Schema(description = "相对时间")
    private String timeText;
    @Schema(description = "审核状态")
    private String status;
    @Schema(description = "驳回原因")
    private String rejectReason;
    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private java.util.Date createdAt;
}
