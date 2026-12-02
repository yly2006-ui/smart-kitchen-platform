package com.ruoyi.cook.recipe.domain.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "菜谱分类分组VO")
public class CookCategoryGroupVO {

    @Schema(description = "分组编码：chinese-中华菜系，scene-场景分类，more-更多分类")
    private String groupCode;

    @Schema(description = "分组名称")
    private String groupName;

    @Schema(description = "分类列表")
    private List<CookCategoryVO> items;
}
