package com.ruoyi.cook.community.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 分享动态请求
 */
@Data
@Schema(description = "分享动态请求")
public class SharePostRequest {
    @Schema(description = "目标类型：user-用户，group-群聊")
    private String targetType;

    @Schema(description = "目标ID：用户ID或群组ID")
    private Long targetId;

    @Schema(description = "附言（可选）")
    private String text;
}
