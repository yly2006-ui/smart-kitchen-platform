package com.ruoyi.cook.ai.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * AI 食物识图请求。
 */
@Data
@Schema(description = "AI食物识图请求")
public class AiRecognizeFoodRequest
{
    @Schema(description = "媒体资源ID，已接入上传模块后可传，后端会自动查本地文件转 base64 传给视觉模型")
    private Long imageMediaId;

    @Size(max = 500, message = "图片地址不能超过500个字符")
    @Schema(description = "图片公网地址（与 imageMediaId 二选一），优先使用 imageMediaId", example = "https://example.com/food.jpg")
    private String imageUrl;
}
