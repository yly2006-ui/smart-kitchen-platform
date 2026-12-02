package com.ruoyi.cook.message.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * WebSocket 聊天请求 DTO - 通过 type 字段区分消息类型：send私聊、send_group群聊、read已读、ping心跳
 */
@Data
@Schema(description = "WebSocket 聊天请求")
public class WsChatRequest
{
    @Schema(description = "消息类型：send/read/ping", example = "send")
    private String type;

    @Schema(description = "会话ID", example = "1")
    private Long conversationId;

    @Schema(description = "文本消息内容", example = "你好")
    private String content;

    @Schema(description = "图片资源ID（上传后返回的 mediaId，有值时为图片消息）", example = "123")
    private Long mediaId;

    @Schema(description = "最后已读消息ID", example = "1001")
    private Long lastReadMessageId;

    @Schema(description = "群组ID", example = "1")
    private Long groupId;
}
