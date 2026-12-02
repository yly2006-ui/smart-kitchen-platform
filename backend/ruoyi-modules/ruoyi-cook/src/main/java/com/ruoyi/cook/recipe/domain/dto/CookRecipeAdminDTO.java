package com.ruoyi.cook.recipe.domain.dto;

import java.util.List;
import com.ruoyi.cook.recipe.domain.model.Ingredient;
import com.ruoyi.cook.recipe.domain.model.Step;
import com.ruoyi.cook.recipe.domain.model.Tip;
import com.ruoyi.cook.recipe.domain.model.VideoInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
@Schema(description = "管理端新增/编辑菜谱DTO")
public class CookRecipeAdminDTO {

    @Schema(description = "菜谱标题")
    @NotBlank(message = "菜谱标题不能为空")
    private String title;

    @Schema(description = "分类编码")
    @NotBlank(message = "分类不能为空")
    private String categoryCode;

    @Schema(description = "难度：easy-简单，medium-中等，hard-困难")
    @NotBlank(message = "难度不能为空")
    private String difficulty;

    @Schema(description = "烹饪时间")
    @NotBlank(message = "烹饪时间不能为空")
    private String cookTime;

    @Schema(description = "份量")
    private String serving;

    @Schema(description = "菜谱简介")
    @NotBlank(message = "菜谱简介不能为空")
    private String intro;

    @Schema(description = "封面媒体ID")
    private Long coverMediaId;

    @Schema(description = "食材清单")
    @NotEmpty(message = "食材清单不能为空")
    private List<Ingredient> ingredientsJson;

    @Schema(description = "步骤")
    @NotEmpty(message = "图文步骤不能为空")
    private List<Step> stepsJson;

    @Schema(description = "小贴士JSON")
    private List<Tip> tipsJson;

    @Schema(description = "视频信息")
    private VideoInfo videoJson;

    @Schema(description = "发布状态：offline-下架，online-已上架")
    private String publishStatus;
}
