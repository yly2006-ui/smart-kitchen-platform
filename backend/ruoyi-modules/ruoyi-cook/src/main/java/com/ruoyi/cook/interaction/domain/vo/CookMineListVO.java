package com.ruoyi.cook.interaction.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "我的点赞/收藏列表及数量汇总")
public class CookMineListVO {

    @Schema(description = "统一列表，type=recipe 返回 CookMineItemVO，type=post 返回 CookPostVO")
    private List<?> list;

    @Schema(description = "菜谱数量")
    private Long recipeCount;

    @Schema(description = "动态数量")
    private Long postCount;

    @Schema(description = "总数量")
    private Long totalCount;
}
