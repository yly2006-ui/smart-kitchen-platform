package com.ruoyi.cook.recipe.domain.model;

import com.fasterxml.jackson.annotation.JsonAnySetter;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "视频信息")
@JsonIgnoreProperties(ignoreUnknown = true)
public class VideoInfo {
    @Schema(description = "视频URL")
    private String url;

    @Schema(description = "封面图URL")
    @JsonProperty("cover")
    private String coverUrl;

    @Schema(description = "HLS播放地址")
    private String hlsUrl;

    @Schema(description = "时长")
    private String duration;

    @Schema(description = "视频状态")
    private String status;

    @Schema(description = "媒体ID")
    private Long mediaId;

    // 向后兼容：接受 coverUrl 等字段名
    @JsonAnySetter
    public void handleUnknown(String key, Object value) {
        if (value == null) return;
        if ("coverUrl".equals(key)) {
            this.coverUrl = value.toString();
        }
    }
}
