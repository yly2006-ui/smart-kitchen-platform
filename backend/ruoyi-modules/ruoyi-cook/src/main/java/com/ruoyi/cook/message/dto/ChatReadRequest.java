package com.ruoyi.cook.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 会话已读请求 DTO
 */
@Data
@Schema(description = "会话已读请求")
public class ChatReadRequest
{
    @NotNull(message = "最后已读消息ID不能为空")
    @Schema(description = "最后已读消息ID", example = "1001")
    private Long lastReadMessageId;
}
