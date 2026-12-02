package com.ruoyi.cook.operation.vo;

import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class FeedbackVO {
    private Long id;
    private Long userId;
    private String userNickname;
    private String type;
    private String content;
    private List<Long> mediaIds;
    private String contact;
    private String status;
    private String replyContent;
    private Date repliedAt;
    private Date createdAt;
}
