package com.ruoyi.cook.recipe.domain.model;

import com.fasterxml.jackson.annotation.JsonAlias;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "小贴士")
public class Tip {
    @Schema(description = "贴士内容")
    @JsonAlias("content")
    private String text;
}
