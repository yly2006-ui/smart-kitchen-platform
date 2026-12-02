package com.ruoyi.cook.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 管理端模型配置保存请求。
 */
@Data
@Schema(description = "模型配置保存请求")
public class AiModelConfigRequest
{
    @NotBlank(message = "模型名称不能为空")
    @Size(max = 100, message = "模型名称不能超过100个字符")
    @Schema(description = "模型展示名称", example = "通义千问")
    private String name;

    @NotBlank(message = "模型标识不能为空")
    @Size(max = 120, message = "模型标识不能超过120个字符")
    @Schema(description = "模型标识", example = "qwen-plus")
    private String modelCode;

    @Size(max = 1000, message = "API Key密文不能超过1000个字符")
    @Schema(description = "API Key密文，编辑时不传或传空表示保持原Key不变", example = "sk-xxxxxxxx")
    private String encryptedApiKey;

    @Size(max = 1000, message = "API Key不能超过1000个字符")
    @Schema(description = "兼容前端回传的API Key字段；编辑时不传、传空或传脱敏值表示保持原Key不变", example = "sk-xxxxxxxx")
    private String apiKey;

    @Size(max = 500, message = "API地址不能超过500个字符")
    @Schema(description = "API Base URL", example = "https://dashscope.aliyuncs.com/api/v1")
    private String apiBaseUrl;
}
