
package com.ruoyi.cook.operation.domain;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.Date;

@Data
@TableName("cook_feedbacks")
public class CookFeedbacks {

    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField("user_id")
    private Long userId;

    @TableField("type")
    private String type;

    @TableField("content")
    private String content;

    @TableField("media_ids_json")
    private String mediaIdsJson;

    @TableField("contact")
    private String contact;

    @TableField("status")
    private String status;

    @TableField("reply_content")
    private String replyContent;

    @TableField("reply_at")
    private Date replyAt;

    @TableField("created_at")
    private Date createdAt;

    @TableField("updated_at")
    private Date updatedAt;
}
