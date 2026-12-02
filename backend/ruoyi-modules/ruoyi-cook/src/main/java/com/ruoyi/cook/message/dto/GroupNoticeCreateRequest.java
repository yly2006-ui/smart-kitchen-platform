package com.ruoyi.cook.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 创建群公告请求 DTO
 */
@Data
@Schema(description = "创建群公告请求")
public class GroupNoticeCreateRequest
{
    @NotBlank(message = "公告标题不能为空")
    @Size(max = 200, message = "公告标题不能超过200个字符")
    @Schema(description = "公告标题")
    private String title;

    @Schema(description = "公告内容")
    private String content;
}
