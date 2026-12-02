package com.ruoyi.cook.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端保存 Prompt 和 Few-shot 请求。
 */
@Data
@Schema(description = "AI模型Prompt保存请求",
        example = "{\"systemPrompt\":\"你是码上智厨的AI营养师，回答要温和、具体、可执行。\",\"fewShotExamples\":[{\"user\":\"减脂晚餐怎么吃\",\"assistant\":\"优先保证蛋白质和蔬菜，主食控制在一拳左右。\"}]}")
public class AiPromptRequest
{
    @Schema(description = "系统提示词", example = "你是码上智厨的AI营养师，回答要温和、具体、可执行。")
    private String systemPrompt;

    @Schema(description = "Few-shot预设问答数组，将写入configJson.fewShotExamples；查询接口返回的fewShotExamples可直接回填；传[]表示清空，不传表示不更新",
            example = "[{\"user\":\"减脂晚餐怎么吃\",\"assistant\":\"优先保证蛋白质和蔬菜，主食控制在一拳左右。\"}]")
    private Object fewShotExamples;
}
