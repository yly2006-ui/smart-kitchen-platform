package com.ruoyi.cook.recipe.domain.model;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "步骤")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Step {
    @Schema(description = "步骤序号")
    private Integer stepNo;

    @Schema(description = "步骤内容")
    private String content;

    @Schema(description = "步骤图片媒体ID，关联cook_media_assets")
    private Long mediaId;

    @Schema(description = "步骤图片URL（详情接口自动填充）")
    private String imageUrl;

    // 向后兼容：接受 step/stepNo/description/text/desc 等字段名
    @JsonAnySetter
    public void handleUnknown(String key, Object value) {
        if (value == null) return;
        switch (key) {
            case "step" -> this.stepNo = value instanceof Number n ? n.intValue() : Integer.parseInt(value.toString());
            case "description", "text", "desc" -> this.content = value.toString();
        }
    }
}
