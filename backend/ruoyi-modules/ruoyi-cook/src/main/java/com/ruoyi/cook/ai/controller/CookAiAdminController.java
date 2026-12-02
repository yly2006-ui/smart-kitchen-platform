package com.ruoyi.cook.ai.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.cook.ai.dto.AiFlagRequest;
import com.ruoyi.cook.ai.dto.AiModelConfigRequest;
import com.ruoyi.cook.ai.dto.AiModelParamsRequest;
import com.ruoyi.cook.ai.dto.AiModelRequest;
import com.ruoyi.cook.ai.dto.AiPromptRequest;
import com.ruoyi.cook.ai.service.IAiService;
import com.ruoyi.cook.ai.vo.AiConversationLogStatsVo;
import com.ruoyi.cook.ai.vo.AiConversationDetailVo;
import com.ruoyi.cook.ai.vo.AiConversationVo;
import com.ruoyi.cook.ai.vo.AiModelConfigVo;
import com.ruoyi.cook.ai.vo.AiModelParamsVo;
import com.ruoyi.cook.ai.vo.AiModelTestVo;
import com.ruoyi.cook.ai.vo.AiModelVo;
import com.ruoyi.cook.ai.vo.AiPromptVo;
import com.ruoyi.cook.ai.vo.AiRecognitionLogStatsVo;
import com.ruoyi.cook.ai.vo.AiRecognitionVo;
import com.ruoyi.cook.common.domain.vo.PageVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理端 AI 运维接口。
 * <p>
 * 管理员可维护模型配置、启用默认模型、测试连通性，并查看/标记 AI 对话和识图日志。
 * </p>
 */
@Tag(name = "管理端-AI运维", description = "AI模型配置、对话日志、识图日志和内容标记")
@RestController
@RequestMapping("/api/admin/v1/ai")
public class CookAiAdminController
{
    @Autowired
    private IAiService aiService;

    private static final String PROMPT_SAVE_REQUEST_EXAMPLE = "{\n"
            + "  \"systemPrompt\": \"你是码上智厨的AI营养师，回答要温和、具体、可执行。\",\n"
            + "  \"fewShotExamples\": [\n"
            + "    {\n"
            + "      \"user\": \"减脂晚餐怎么吃\",\n"
            + "      \"assistant\": \"优先保证蛋白质和蔬菜，主食控制在一拳左右。\"\n"
            + "    }\n"
            + "  ]\n"
            + "}";

    private static final String PROMPT_QUERY_RESPONSE_EXAMPLE = "{\n"
            + "  \"code\": 200,\n"
            + "  \"msg\": \"操作成功\",\n"
            + "  \"data\": {\n"
            + "    \"modelId\": 1,\n"
            + "    \"systemPrompt\": \"你是码上智厨的AI营养师，回答要温和、具体、可执行。\",\n"
            + "    \"fewShotExamples\": [\n"
            + "      {\n"
            + "        \"user\": \"减脂晚餐怎么吃\",\n"
            + "        \"assistant\": \"优先保证蛋白质和蔬菜，主食控制在一拳左右。\"\n"
            + "      }\n"
            + "    ],\n"
            + "    \"configJson\": {\n"
            + "      \"temperature\": 0.7,\n"
            + "      \"maxTokens\": 2048,\n"
            + "      \"topP\": 0.9,\n"
            + "      \"repetitionPenalty\": 1.1,\n"
            + "      \"fewShotExamples\": [\n"
            + "        {\n"
            + "          \"user\": \"减脂晚餐怎么吃\",\n"
            + "          \"assistant\": \"优先保证蛋白质和蔬菜，主食控制在一拳左右。\"\n"
            + "        }\n"
            + "      ]\n"
            + "    }\n"
            + "  }\n"
            + "}";

    @Operation(summary = "AI模型列表", description = "分页返回AI模型配置，支持按模型类型、状态和关键词筛选；configJson以JSON对象返回，供模型配置表格和编辑弹窗回显使用")
    @RequiresPermissions("cook:ai:model:list")
    @GetMapping("/models")
    public R<PageVo<AiModelVo>> listModels(
            @Parameter(description = "模型类型：chat/vision", example = "chat") @RequestParam(required = false) String modelType,
            @Parameter(description = "状态：enabled/disabled", example = "enabled") @RequestParam(required = false) String status,
            @Parameter(description = "模型名称、供应商或模型标识关键词", example = "qwen") @RequestParam(required = false) String keyword,
            @Parameter(description = "页码", example = "1") @RequestParam(required = false) Integer page,
            @Parameter(description = "每页数量", example = "20") @RequestParam(required = false) Integer pageSize)
    {
        return R.ok(aiService.listModels(modelType, status, keyword, page, pageSize));
    }

    @Operation(hidden = true)
    @RequiresPermissions("cook:ai:model:query")
    @GetMapping("/models/{id}")
    public R<AiModelVo> getModel(@Parameter(description = "模型ID", example = "1") @PathVariable Long id)
    {
        return R.ok(aiService.getModel(id));
    }

    @Operation(summary = "添加AI模型", description = "新增对话模型或视觉模型，可直接设为该类型默认模型；configJson支持JSON对象入参，并兼容旧版JSON字符串入参")
    @RequiresPermissions("cook:ai:model:add")
    @PostMapping("/models")
    public R<AiModelVo> createModel(@Valid @RequestBody AiModelRequest request)
    {
        return R.ok(aiService.createModel(request));
    }

    @Operation(hidden = true)
    @RequiresPermissions("cook:ai:model:edit")
    @PutMapping("/models/{id}")
    public R<AiModelVo> updateModel(@Parameter(description = "模型ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody AiModelRequest request)
    {
        return R.ok(aiService.updateModel(id, request));
    }

    @Operation(summary = "删除AI模型", description = "软删除非默认AI模型；默认模型需要先切换后才能删除")
    @RequiresPermissions("cook:ai:model:remove")
    @DeleteMapping("/models/{id}")
    public R<?> deleteModel(@Parameter(description = "模型ID", example = "1") @PathVariable Long id)
    {
        aiService.deleteModel(id);
        return R.ok();
    }

    @Operation(summary = "模型配置接口", description = "查询模型基础配置，用于模型配置弹窗回显；返回模型名称、模型标识、API Key脱敏展示值和API地址")
    @RequiresPermissions("cook:ai:model:query")
    @GetMapping("/models/{id}/config")
    public R<AiModelConfigVo> getModelConfig(@Parameter(description = "模型ID", example = "1") @PathVariable Long id)
    {
        return R.ok(aiService.getModelConfig(id));
    }

    @Operation(summary = "模型配置接口", description = "保存模型基础配置；API Key不传或传空时保留原值")
    @RequiresPermissions("cook:ai:model:edit")
    @PutMapping("/models/{id}/config")
    public R<AiModelVo> saveModelConfig(@Parameter(description = "模型ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody AiModelConfigRequest request)
    {
        return R.ok(aiService.saveModelConfig(id, request));
    }

    @Operation(summary = "模型参数配置接口", description = "查询模型参数配置，用于页面底部模型参数表单回显")
    @RequiresPermissions("cook:ai:model:query")
    @GetMapping("/models/{id}/params")
    public R<AiModelParamsVo> getModelParams(@Parameter(description = "模型ID", example = "1") @PathVariable Long id)
    {
        return R.ok(aiService.getModelParams(id));
    }

    @Operation(summary = "模型参数配置接口", description = "保存模型参数配置；仅更新temperature、maxTokens、topP、repetitionPenalty和systemPrompt，保留Few-shot等其它配置")
    @RequiresPermissions("cook:ai:model:edit")
    @PutMapping("/models/{id}/params")
    public R<AiModelVo> saveModelParams(@Parameter(description = "模型ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody AiModelParamsRequest request)
    {
        return R.ok(aiService.saveModelParams(id, request));
    }

    @Operation(summary = "启用默认模型", description = "启用某个chat模型为默认对话模型，后续AI问答会调用该模型；不会影响vision识图模型")
    @RequiresPermissions("cook:ai:model:edit")
    @PostMapping("/models/{id}/enable")
    public R<AiModelVo> enableModel(@Parameter(description = "模型ID", example = "1") @PathVariable Long id)
    {
        return R.ok(aiService.enableModel(id));
    }

    @Operation(summary = "模型连通测试", description = "记录测试状态、耗时和摘要；chat模型按供应商OpenAI兼容接口真实测试")
    @RequiresPermissions("cook:ai:model:test")
    @PostMapping("/models/{id}/test")
    public R<AiModelTestVo> testModel(@Parameter(description = "模型ID", example = "1") @PathVariable Long id)
    {
        return R.ok(aiService.testModel(id));
    }

    @Operation(summary = "prompt配置接口", description = "查询模型Prompt配置，返回systemPrompt和fewShotExamples；fewShotExamples为预设问答数组，前端可直接回填到保存Prompt接口")
    @ApiResponse(responseCode = "200", description = "查询成功，data.fewShotExamples为问答对数组",
            content = @Content(mediaType = "application/json",
                    examples = @ExampleObject(name = "Prompt配置查询范例", value = PROMPT_QUERY_RESPONSE_EXAMPLE)))
    @RequiresPermissions("cook:ai:model:query")
    @GetMapping("/models/{id}/prompt")
    public R<AiPromptVo> getPrompt(@Parameter(description = "模型ID", example = "1") @PathVariable Long id)
    {
        return R.ok(aiService.getPrompt(id));
    }

    @Operation(summary = "prompt配置接口", description = "保存模型Prompt配置；仅更新systemPrompt和fewShotExamples，保留模型参数配置；传fewShotExamples: []表示清空，不传fewShotExamples表示不更新",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(description = "Prompt配置保存请求；前端只传fewShotExamples字段",
                    required = true,
                    content = @Content(mediaType = "application/json",
                            examples = @ExampleObject(name = "Prompt配置保存范例", value = PROMPT_SAVE_REQUEST_EXAMPLE))))
    @RequiresPermissions("cook:ai:model:edit")
    @PutMapping("/models/{id}/prompt")
    public R<AiModelVo> savePrompt(@Parameter(description = "模型ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody AiPromptRequest request)
    {
        return R.ok(aiService.savePrompt(id, request));
    }

    @Operation(summary = "AI对话日志", description = "按会话聚合查看AI问答日志，支持关键词、标记和模型类型筛选；用于管理端日志列表")
    @RequiresPermissions("cook:ai:log:list")
    @GetMapping("/conversation-logs")
    public R<PageVo<AiConversationVo>> listConversationLogs(
            @Parameter(description = "用户昵称或消息内容关键词", example = "减脂") @RequestParam(required = false) String keyword,
            @Parameter(description = "标记：normal/warning/violation", example = "warning") @RequestParam(required = false) String flag,
            @Parameter(description = "模型类型：chat/vision", example = "chat") @RequestParam(required = false) String modelType,
            @Parameter(description = "页码", example = "1") @RequestParam(required = false) Integer page,
            @Parameter(description = "每页数量", example = "20") @RequestParam(required = false) Integer pageSize)
    {
        return R.ok(aiService.listConversationLogs(keyword, flag, modelType, page, pageSize));
    }

    @Operation(summary = "AI对话日志顶部统计", description = "统计全部未删除AI会话的total/normal/warning/violation；一个会话内存在违规优先计为violation，其次warning，否则normal，用于日志顶部卡片")
    @RequiresPermissions("cook:ai:log:list")
    @GetMapping("/conversation-logs/stats")
    public R<AiConversationLogStatsVo> getConversationLogStats()
    {
        return R.ok(aiService.getConversationLogStats());
    }

    @Operation(summary = "AI对话日志详情", description = "查看某个AI会话的完整用户提问和AI回复")
    @RequiresPermissions("cook:ai:log:query")
    @GetMapping("/conversation-logs/{id}")
    public R<AiConversationDetailVo> getConversationLog(@Parameter(description = "AI会话ID", example = "10001") @PathVariable Long id)
    {
        return R.ok(aiService.getConversationLog(id));
    }

    @Operation(summary = "标记AI对话", description = "将AI会话标记为正常、警告或违规")
    @RequiresPermissions("cook:ai:log:mark")
    @PostMapping("/conversation-logs/{id}/mark")
    public R<AiConversationDetailVo> markConversation(@Parameter(description = "AI会话ID", example = "10001") @PathVariable Long id,
            @Valid @RequestBody AiFlagRequest request)
    {
        return R.ok(aiService.markConversation(id, request));
    }

    @Operation(summary = "AI识图日志", description = "查看所有用户的识图日志，支持状态、用户、菜品关键词和timeRange筛选；timeRange为空时按all返回全量，非法值返回参数错误")
    @RequiresPermissions("cook:ai:recognition:list")
    @GetMapping("/recognition-logs")
    public R<PageVo<AiRecognitionVo>> listRecognitionLogs(
            @Parameter(description = "菜品名或用户昵称关键词", example = "沙拉") @RequestParam(required = false) String keyword,
            @Parameter(description = "识图状态：success/failed/unknown", example = "success") @RequestParam(required = false) String status,
            @Parameter(description = "用户ID", example = "1") @RequestParam(required = false) Long userId,
            @Parameter(description = "时间范围：all/today/last7days/last30days，默认all", example = "today") @RequestParam(required = false) String timeRange,
            @Parameter(description = "页码", example = "1") @RequestParam(required = false) Integer page,
            @Parameter(description = "每页数量", example = "20") @RequestParam(required = false) Integer pageSize)
    {
        return R.ok(aiService.listRecognitionLogs(keyword, status, userId, timeRange, page, pageSize));
    }

    @Operation(summary = "AI识图日志顶部统计", description = "按timeRange统计未删除识图日志的total/success/failed/unknown；timeRange支持all/today/last7days/last30days，默认all")
    @RequiresPermissions("cook:ai:recognition:list")
    @GetMapping("/recognition-logs/stats")
    public R<AiRecognitionLogStatsVo> getRecognitionLogStats(
            @Parameter(description = "时间范围：all/today/last7days/last30days，默认all", example = "today") @RequestParam(required = false) String timeRange)
    {
        return R.ok(aiService.getRecognitionLogStats(timeRange));
    }

    @Operation(summary = "AI识图日志详情", description = "查看识图图片、识别结果、营养结构、候选结果和免责声明")
    @RequiresPermissions("cook:ai:recognition:query")
    @GetMapping("/recognition-logs/{id}")
    public R<AiRecognitionVo> getRecognitionLog(@Parameter(description = "识图日志ID", example = "1") @PathVariable Long id)
    {
        return R.ok(aiService.getRecognitionLog(id));
    }

    @Operation(summary = "删除AI识图日志", description = "软删除识图日志，用户端历史同步不可见")
    @RequiresPermissions("cook:ai:recognition:remove")
    @DeleteMapping("/recognition-logs/{id}")
    public R<?> deleteRecognitionLog(@Parameter(description = "识图日志ID", example = "1") @PathVariable Long id)
    {
        aiService.deleteRecognitionLog(id);
        return R.ok();
    }
}
