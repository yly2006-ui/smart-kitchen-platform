package com.ruoyi.cook.operation.vo;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AdminGroupMemberVo
{
    private Long userId;
    private String nickname;
    private String avatarUrl;
    private String role;
    private LocalDateTime joinedAt;
}
