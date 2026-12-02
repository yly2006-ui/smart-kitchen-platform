package com.ruoyi.cook.search.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 热搜词 VO — 热词、搜索次数、排名
 */
@Data
@Schema(description = "热搜词VO")
public class CookHotSearchVO {

    /** 热搜词 */
    @Schema(description = "热搜词")
    private String keyword;

    /** 搜索次数 */
    @Schema(description = "搜索次数")
    private Long count;

    /** 排名 */
    @Schema(description = "排名")
    private Integer rank;
}
