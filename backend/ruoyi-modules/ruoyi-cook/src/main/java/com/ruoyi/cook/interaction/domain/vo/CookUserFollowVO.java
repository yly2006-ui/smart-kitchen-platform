package com.ruoyi.cook.interaction.domain.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

/**
 * 用户关注视图对象
 * 展示关注列表时返回的用户信息和关注时间
 */
@Data
@Schema(description = "用户关注VO")
public class CookUserFollowVO {

    @Schema(description = "被关注用户ID")
    private Long userId;

    @Schema(description = "用户昵称")
    private String nickName;

    @Schema(description = "头像URL")
    private String avatar;

    @Schema(description = "关注时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date followTime;
}
