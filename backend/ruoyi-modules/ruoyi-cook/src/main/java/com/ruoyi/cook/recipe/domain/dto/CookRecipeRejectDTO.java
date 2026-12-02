package com.ruoyi.cook.recipe.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "驳回菜谱请求")
public class CookRecipeRejectDTO {

    @NotBlank(message = "驳回原因不能为空")
    @Schema(description = "驳回原因")
    private String rejectReason;

    @Schema(description = "补充说明")
    private String supplementaryNote;
}
