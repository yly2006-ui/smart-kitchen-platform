
package com.ruoyi.cook.user.vo;

import lombok.Data;

import java.util.Date;
import java.time.LocalDate;
import java.util.List;

@Data
public class UserProfileVO {
    private Long userId;
    private String phone;
    private String nickname;
    private String avatarUrl;
    private String  gender;
    private LocalDate birthday;
    private String region;
    private String bio;
    private List<String> interestTags;
    private String  status;
    private Date createdAt;
    private List<Long> followingIds;
    private List<Long> followerIds;
}
