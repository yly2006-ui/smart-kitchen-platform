package com.ruoyi.cook.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * AI 模型配置展示对象。
 */
@Data
@Schema(description = "模型配置")
public class AiModelConfigVo
{
    @Schema(description = "模型ID", example = "1")
    private Long modelId;

    @Schema(description = "模型展示名称", example = "通义千问")
    private String name;

    @Schema(description = "模型标识", example = "qwen-plus")
    private String modelCode;

    @Schema(description = "API Key脱敏展示值，不可用于调用模型；未配置返回未配置", example = "sk-****5678")
    private String apiKey;

    @Schema(description = "API Base URL", example = "https://dashscope.aliyuncs.com/api/v1")
    private String apiBaseUrl;
}
