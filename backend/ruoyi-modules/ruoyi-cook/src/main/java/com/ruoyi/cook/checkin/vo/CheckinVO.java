
package com.ruoyi.cook.checkin.vo;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
public class CheckinVO {
    private Long id;
    private Long userId;
    private Long recipeId;
    private String recipeName;
    private String recipeAuthor;
    private Long recipeCoverMediaId;
    private String note;
    private List<Long> mediaIds;
    private Long postId;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createdAt;
}
