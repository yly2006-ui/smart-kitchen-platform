package com.ruoyi.cook.operation.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端仪表盘概览数据。
 */
@Data
@Schema(description = "管理端仪表盘顶部统计指标")
public class AdminDashboardSummaryVo
{
    @Schema(description = "今日新增用户数，统计cook_users.created_at落在今日且未删除的用户", example = "18")
    private Long todayNewUserCount;

    @Schema(description = "今日新增用户较昨日变化百分比字符串，正数带+，负数带-，零为0.0", example = "+12.5")
    private String todayNewUserChangePercent;

    @Schema(description = "今日菜谱发布数，统计已发布且已上线、updated_at落在今日的菜谱", example = "9")
    private Long todayPublishedRecipeCount;

    @Schema(description = "今日菜谱发布数较昨日变化百分比字符串，正数带+，负数带-，零为0.0", example = "-12.5")
    private String todayPublishedRecipeChangePercent;

    @Schema(description = "今日AI接口调用次数，包含用户对话请求和识图请求", example = "126")
    private Long todayAiCallCount;

    @Schema(description = "今日AI接口调用次数较昨日变化百分比字符串，正数带+，负数带-，零为0.0", example = "+100.0")
    private String todayAiCallChangePercent;

    @Schema(description = "当前WebSocket唯一在线用户数，按userId去重统计", example = "7")
    private Long websocketOnlineUserCount;

    @Schema(description = "今日WebSocket在线峰值较昨日峰值变化百分比字符串，正数带+，负数带-，零为0.0", example = "0.0")
    private String websocketOnlinePeakChangePercent;
}
