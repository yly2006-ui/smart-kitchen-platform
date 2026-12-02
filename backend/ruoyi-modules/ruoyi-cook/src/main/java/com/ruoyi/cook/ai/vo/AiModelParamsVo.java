package com.ruoyi.cook.ai.vo;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * AI 模型参数配置展示对象。
 */
@Data
@Schema(description = "模型参数配置")
public class AiModelParamsVo
{
    @Schema(description = "模型ID", example = "1")
    private Long modelId;

    @Schema(description = "温度，控制回答随机性", example = "0.7")
    private BigDecimal temperature;

    @Schema(description = "单次回答最大Token数量", example = "2048")
    private Integer maxTokens;

    @Schema(description = "Top-P核采样参数", example = "0.9")
    private BigDecimal topP;

    @Schema(description = "重复惩罚", example = "1.1")
    private BigDecimal repetitionPenalty;

    @Schema(description = "系统提示词", example = "你是码上智厨平台的AI营养师，专注于为用户提供健康饮食建议和营养分析。")
    private String systemPrompt;
}
