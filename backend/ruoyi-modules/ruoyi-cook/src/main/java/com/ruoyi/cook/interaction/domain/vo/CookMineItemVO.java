package com.ruoyi.cook.interaction.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@Schema(description = "我的点赞/收藏统一列表")
public class CookMineItemVO {

    @Schema(description = "类型，recipe=菜谱，post=动态")
    private String type;

    @Schema(description = "类型ID")
    private Long typeId;

    @Schema(description = "类型封面或头像")
    private String typeAvatar;

    @Schema(description = "类型名称")
    private String typeName;

    @Schema(description = "类型简介")
    private String typeIntro;

    @Schema(description = "作者ID")
    private Long authorId;

    @Schema(description = "作者名称")
    private String authorName;

    @Schema(description = "作者头像")
    private String authorAvatar;

    @Schema(description = "当前用户是否已点赞")
    private Boolean isLiked;

    @Schema(description = "当前用户是否已收藏")
    private Boolean isFavorited;

    @Schema(description = "互动时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date interactionTime;
}
