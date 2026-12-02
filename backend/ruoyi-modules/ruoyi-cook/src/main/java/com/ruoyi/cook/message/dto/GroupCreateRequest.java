package com.ruoyi.cook.message.dto;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/**
 * 新建群组请求 DTO
 */
@Data
@Schema(description = "新建群组请求")
public class GroupCreateRequest
{
    @NotBlank(message = "群组名称不能为空")
    @Schema(description = "群组名称", example = "健康饮食群")
    private String name;

    @Schema(description = "群头像图标（emoji）", example = "🍜")
    private String icon;

    @Schema(description = "群头像背景色（hex）", example = "#FF6B6B")
    private String color;

    @Schema(description = "群简介", example = "一起分享健康食谱")
    private String intro;

    @Schema(description = "初始群公告", example = "欢迎进群，请文明交流")
    private String notice;

    @Schema(description = "初始邀请成员用户ID列表")
    private List<Long> memberUserIds;
}
