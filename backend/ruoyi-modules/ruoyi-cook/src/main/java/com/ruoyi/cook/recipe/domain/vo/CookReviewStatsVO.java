package com.ruoyi.cook.recipe.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "菜谱审核统计VO")
public class CookReviewStatsVO {

    @Schema(description = "待审核数量")
    private long pendingCount;

    @Schema(description = "已通过数量")
    private long approvedCount;

    @Schema(description = "已驳回数量")
    private long rejectedCount;

    @Schema(description = "通过率（百分比）")
    private String passRate;
}
