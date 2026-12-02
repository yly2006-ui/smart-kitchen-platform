package com.ruoyi.cook.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建单聊会话请求 DTO - 传入目标用户 ID 即可创建或获取已有会话
 */
@Data
@Schema(description = "创建单聊会话请求")
public class ChatConversationCreateRequest
{
    @NotNull(message = "目标用户ID不能为空")
    @Schema(description = "目标用户ID", example = "2")
    private Long targetUserId;
}
