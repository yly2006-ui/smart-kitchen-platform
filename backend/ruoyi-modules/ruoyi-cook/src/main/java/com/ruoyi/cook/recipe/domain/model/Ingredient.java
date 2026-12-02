package com.ruoyi.cook.recipe.domain.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "食材")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Ingredient {
    @Schema(description = "食材名")
    private String name;
    @Schema(description = "用量")
    private String amount;
}
