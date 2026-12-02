package com.ruoyi.cook.recipe.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "下架菜谱请求")
public class CookRecipeBlockDTO {

    @NotBlank(message = "下架原因不能为空")
    @Schema(description = "下架原因")
    private String reason;
}
