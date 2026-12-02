package com.ruoyi.cook.recipe.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
@Schema(description = "批量删除菜谱请求")
public class CookRecipeBatchDeleteDTO {

    @NotEmpty(message = "请选择要删除的菜谱")
    @Schema(description = "菜谱ID列表", requiredMode = Schema.RequiredMode.REQUIRED, example = "[1,2,3]")
    private List<Long> ids;
}
