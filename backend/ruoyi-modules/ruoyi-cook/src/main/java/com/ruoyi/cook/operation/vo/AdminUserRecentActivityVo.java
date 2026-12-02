package com.ruoyi.cook.operation.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * 管理端用户详情最近动态。
 */
@Data
public class AdminUserRecentActivityVo
{
    private LocalDateTime activityTime;
    private String action;
    private String targetType;
    private Long targetId;
    private String targetTitle;
    private String description;
}
