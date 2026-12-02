package com.ruoyi.cook.operation.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 管理端用户处罚请求。
 */
@Data
@Schema(description = "用户处罚请求")
public class UserPenaltyRequest
{
    @Schema(description = "处罚时长类型：SEVEN_DAYS-7天，THIRTY_DAYS-30天，NINETY_DAYS-90天，PERMANENT-永久",
            allowableValues = {"SEVEN_DAYS", "THIRTY_DAYS", "NINETY_DAYS", "PERMANENT"},
            example = "SEVEN_DAYS")
    private String durationType;

    @Schema(description = "处罚理由，不能为空", example = "发布违规内容")
    private String reason;
}
