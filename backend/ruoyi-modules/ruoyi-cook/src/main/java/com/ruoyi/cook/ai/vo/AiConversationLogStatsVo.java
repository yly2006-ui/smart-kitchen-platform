package com.ruoyi.cook.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端 AI 对话日志顶部统计。
 */
@Data
@Schema(description = "AI对话日志顶部统计")
public class AiConversationLogStatsVo
{
    @Schema(description = "AI对话会话总数", example = "120")
    private Long total;

    @Schema(description = "正常会话数", example = "108")
    private Long normal;

    @Schema(description = "警告会话数", example = "9")
    private Long warning;

    @Schema(description = "违规会话数", example = "3")
    private Long violation;
}
