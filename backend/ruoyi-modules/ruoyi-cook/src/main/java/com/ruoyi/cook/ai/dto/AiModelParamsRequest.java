package com.ruoyi.cook.ai.dto;

import java.math.BigDecimal;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;

/**
 * 管理端模型参数配置保存请求。
 */
@Data
@Schema(description = "模型参数配置保存请求")
public class AiModelParamsRequest
{
    @DecimalMin(value = "0", message = "温度不能小于0")
    @DecimalMax(value = "2", message = "温度不能大于2")
    @Schema(description = "温度，控制回答随机性", example = "0.7")
    private BigDecimal temperature;

    @Min(value = 1, message = "最大Token数不能小于1")
    @Max(value = 200000, message = "最大Token数不能超过200000")
    @Schema(description = "单次回答最大Token数量", example = "2048")
    private Integer maxTokens;

    @DecimalMin(value = "0", message = "Top-P不能小于0")
    @DecimalMax(value = "1", message = "Top-P不能大于1")
    @Schema(description = "Top-P核采样参数", example = "0.9")
    private BigDecimal topP;

    @DecimalMin(value = "0", message = "重复惩罚不能小于0")
    @DecimalMax(value = "2", message = "重复惩罚不能大于2")
    @Schema(description = "重复惩罚", example = "1.1")
    private BigDecimal repetitionPenalty;

    @Schema(description = "系统提示词", example = "你是码上智厨平台的AI营养师，专注于为用户提供健康饮食建议和营养分析。")
    private String systemPrompt;
}
