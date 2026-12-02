package com.ruoyi.cook.message.dto;

import java.util.List;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

/**
 * 邀请群成员请求 DTO
 */
@Data
@Schema(description = "邀请群成员请求")
public class GroupInviteRequest
{
    @NotEmpty(message = "邀请成员不能为空")
    @Schema(description = "邀请成员用户ID列表")
    private List<Long> memberUserIds;
}
