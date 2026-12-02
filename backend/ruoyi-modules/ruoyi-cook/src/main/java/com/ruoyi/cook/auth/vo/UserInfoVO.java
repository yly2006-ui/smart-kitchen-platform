
package com.ruoyi.cook.auth.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UserInfoVO {
    private Long userId;
    private String phone;
    private String nickname;
    private String avatar;
    private String status;
    private String introduction;//个人简介
    private Long workCount;    // 作品数（动态+菜谱）
    private Long fansCount;    // 粉丝数
    private Long followCount;  // 关注数
    private Long likedCount;   // 获赞数（动态+菜谱+评论）
    private String region;     // 地区
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate birthday;     // 生日
    private String gender;
}
