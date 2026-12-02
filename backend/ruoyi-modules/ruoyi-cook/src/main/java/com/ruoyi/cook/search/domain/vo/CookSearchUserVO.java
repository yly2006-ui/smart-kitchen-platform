package com.ruoyi.cook.search.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 搜索达人结果 VO — 展示达人摘要信息
 */
@Data
@Schema(description = "搜索达人结果VO")
public class CookSearchUserVO {

    /** 用户 ID */
    @Schema(description = "用户ID")
    private Long id;

    /** 昵称 */
    @Schema(description = "昵称")
    private String nickname;

    /** 头像 URL */
    @Schema(description = "头像URL")
    private String avatarUrl;

    /** 个性签名 */
    @Schema(description = "个性签名")
    private String bio;

    /** 粉丝数 */
    @Schema(description = "粉丝数")
    private Long followerCount;

    /** 当前登录用户是否已关注 */
    @Schema(description = "当前登录用户是否已关注")
    private Boolean isFollowed;
}
