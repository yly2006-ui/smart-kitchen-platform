package com.ruoyi.cook.community.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PostAuditVO {

    private Long id;

    private Long userId;

    private String nickname;

    private String avatarUrl;

    private String content;

    private String mediaIdsJson;

    private String topicsJson;

    private String location;

    private Long relatedRecipeId;

    private String sourceType;

    private String visibility;

    private String status;

    private String rejectReason;

    private String blockReason;

    private String blockAction;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updatedAt;

    private Long likeCount;

    private Long commentCount;
}