package com.ruoyi.cook.community.domain.vo;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "评论VO")
public class CookCommentVO {
    @Schema(description = "评论ID")
    private Long id;
    @Schema(description = "评论用户ID")
    private Long userId;
    @Schema(description = "评论用户昵称")
    private String userName;
    @Schema(description = "评论用户头像")
    private String userAvatar;
    @Schema(description = "父评论ID")
    private Long parentId;
    @Schema(description = "评论状态：normal=正常，rejected=违规被屏蔽")
    private String status;
    @Schema(description = "评论内容")
    private String content;
    @Schema(description = "点赞数")
    private Integer likeCount;
    @Schema(description = "相对时间")
    private String timeText;
    @Schema(description = "是否作者本人")
    private Boolean isAuthor;
    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;
    @Schema(description = "回复列表")
    private List<CookCommentVO> replies;
}
