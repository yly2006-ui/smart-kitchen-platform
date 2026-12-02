package com.ruoyi.cook.community.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 热门话题 VO
 */
@Data
@AllArgsConstructor
@Schema(description = "热门话题VO")
public class HotTopicVO {

    @Schema(description = "话题名称")
    private String name;

    @Schema(description = "使用次数")
    private Long count;
}
