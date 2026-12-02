package com.ruoyi.cook.operation.vo;

import lombok.Data;

/**
 * 反馈状态统计。
 */
@Data
public class FeedbackStatsVo
{
    private long pending;
    private long resolved;
    private long total;
}
