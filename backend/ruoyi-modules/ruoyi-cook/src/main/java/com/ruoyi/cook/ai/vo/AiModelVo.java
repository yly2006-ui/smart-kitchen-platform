package com.ruoyi.cook.ai.vo;

import java.time.LocalDateTime;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * AI 模型配置展示对象。
 */
@Data
@Schema(description = "AI模型配置")
public class AiModelVo
{
    @Schema(description = "模型ID", example = "1")
    private Long id;
    @Schema(description = "模型展示名称", example = "通义千问 Plus")
    private String name;
    @Schema(description = "模型类型：chat/vision", example = "chat")
    private String modelType;
    @Schema(description = "供应商：aliyun-qwen/deepseek/zhipu/baidu-qianfan/openai-compatible", example = "aliyun-qwen")
    private String provider;
    @Schema(description = "模型标识", example = "qwen-plus")
    private String modelCode;
    @Schema(description = "API Key脱敏展示值，不可用于调用模型；未配置返回未配置", example = "sk-****5678")
    private String apiKey;
    @Schema(description = "API Base URL", example = "https://dashscope.aliyuncs.com/compatible-mode/v1")
    private String apiBaseUrl;
    @Schema(description = "模型参数JSON对象，包含temperature温度、maxTokens最大Token、topP核采样参数、repetitionPenalty重复惩罚；兼容返回max_tokens/top_p/repetition_penalty",
            example = "{\"temperature\":0.7,\"maxTokens\":2048,\"topP\":0.9,\"repetitionPenalty\":1.1}")
    private Object configJson;
    @Schema(description = "系统提示词", example = "你是码上智厨的AI营养师，回答要温和、具体、可执行。")
    private String systemPrompt;
    @Schema(description = "是否为该类型默认模型", example = "true")
    private Boolean isDefault;
    @Schema(description = "状态：enabled/disabled", example = "enabled")
    private String status;
    @Schema(description = "今日调用次数，统计当天该模型用户提问次数与识图请求次数之和", example = "42")
    private Long todayCallCount;
    @Schema(description = "最近一次连通测试状态", example = "success")
    private String lastTestStatus;
    @Schema(description = "最近一次连通测试耗时，单位毫秒", example = "380")
    private Integer lastTestLatencyMs;
    @Schema(description = "最近一次连通测试摘要", example = "模型连通成功：连通成功")
    private String lastTestMessage;
    @Schema(description = "创建时间", example = "2026-05-25T10:30:00")
    private LocalDateTime createdAt;
    @Schema(description = "更新时间", example = "2026-05-25T10:30:00")
    private LocalDateTime updatedAt;
}
