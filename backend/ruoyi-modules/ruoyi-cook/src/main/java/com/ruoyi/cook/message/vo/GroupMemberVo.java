package com.ruoyi.cook.message.vo;

import java.util.Date;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 群成员 VO - 群组详情中成员的展示对象
 */
@Data
@Schema(description = "群成员")
public class GroupMemberVo
{
    @Schema(description = "用户ID")
    private Long userId;

    @Schema(description = "成员昵称")
    private String nickname;

    @Schema(description = "成员头像")
    private String avatarUrl;

    @Schema(description = "成员角色：owner/admin/member")
    private String role;

    @Schema(description = "入群时间")
    private Date joinedAt;
}
