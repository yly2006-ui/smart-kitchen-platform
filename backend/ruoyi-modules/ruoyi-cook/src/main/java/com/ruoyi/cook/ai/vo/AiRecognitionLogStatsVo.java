package com.ruoyi.cook.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端 AI 识图日志顶部统计。
 */
@Data
@Schema(description = "AI识图日志顶部统计，按timeRange时间范围聚合")
public class AiRecognitionLogStatsVo
{
    @Schema(description = "识图日志总数", example = "88")
    private Long total;

    @Schema(description = "识图成功日志数", example = "76")
    private Long success;

    @Schema(description = "识图失败日志数", example = "8")
    private Long failed;

    @Schema(description = "未知状态日志数", example = "4")
    private Long unknown;
}
