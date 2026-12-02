package com.ruoyi.cook.search.domain.vo;

import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 搜索结果聚合 VO — 包含菜谱分页和达人分页
 */
@Data
@AllArgsConstructor
@Schema(description = "搜索结果聚合")
public class CookSearchVO {

    /** 菜谱分页结果 */
    @Schema(description = "菜谱分页")
    private IPage<CookSearchRecipeVO> recipes;

    /** 达人分页结果 */
    @Schema(description = "达人分页")
    private IPage<CookSearchUserVO> users;
}
