package com.ruoyi.cook.ai.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * AI 模型 Prompt 配置展示对象。
 */
@Data
@Schema(description = "AI模型Prompt配置")
public class AiPromptVo
{
    @Schema(description = "模型ID", example = "1")
    private Long modelId;

    @Schema(description = "系统提示词", example = "你是码上智厨的AI营养师，回答要温和、具体、可执行。")
    private String systemPrompt;

    @Schema(description = "Few-shot预设问答数组，来源于configJson.fewShotExamples；前端可直接作为保存Prompt接口的fewShotExamples字段回填",
            example = "[{\"user\":\"减脂晚餐怎么吃\",\"assistant\":\"优先保证蛋白质和蔬菜，主食控制在一拳左右。\"}]")
    private Object fewShotExamples;

    @Schema(description = "完整模型参数JSON对象，包含temperature、maxTokens、topP、repetitionPenalty和fewShotExamples等",
            example = "{\"temperature\":0.7,\"maxTokens\":2048,\"topP\":0.9,\"repetitionPenalty\":1.1,\"fewShotExamples\":[{\"user\":\"减脂晚餐怎么吃\",\"assistant\":\"优先保证蛋白质和蔬菜，主食控制在一拳左右。\"}]}")
    private Object configJson;
}
