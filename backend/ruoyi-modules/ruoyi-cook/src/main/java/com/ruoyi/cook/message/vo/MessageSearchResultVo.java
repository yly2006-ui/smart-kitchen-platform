package com.ruoyi.cook.message.vo;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 消息中心统一搜索结果 VO - 同时包含私信和群聊的搜索结果
 */
@Data
@Schema(description = "消息中心统一搜索结果")
public class MessageSearchResultVo
{
    @Schema(description = "私信结果")
    private List<PrivateConversationItemVo> privateList;

    @Schema(description = "群聊结果")
    private List<GroupConversationItemVo> groupList;
}
