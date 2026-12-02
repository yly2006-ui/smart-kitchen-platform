
package com.ruoyi.cook.user.dto;

import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Data
public class UserUpdateRequest {
    private String nickname;
    private String avatarUrl;
    private Integer gender;
    private LocalDate birthday;
    private String region;
    private String bio;
}
