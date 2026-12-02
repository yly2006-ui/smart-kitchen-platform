package com.ruoyi.cook.interaction.domain;

import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import lombok.Data;

/**
 * 用户内容交互记录实体
 * 存储用户对内容/用户的行为（关注、点赞、收藏、评论等），支持软状态切换
 */
@Data
@TableName("cook_content_interactions")
public class CookContentInteractions implements java.io.Serializable
{
    private static final long serialVersionUID = 1L;

    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    @TableId(type = IdType.AUTO)
    private Long id;

    /** user_id */
    @Excel(name = "user_id", cellType = ColumnType.NUMERIC)
    private Long userId;

    /** target_type */
    @Excel(name = "target_type")
    private String targetType;

    /** target_id */
    @Excel(name = "target_id", cellType = ColumnType.NUMERIC)
    private Long targetId;

    /** action_type */
    @Excel(name = "action_type")
    private String actionType;

    /** status */
    @Excel(name = "status")
    private String status;

    /** created_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /** updated_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "updated_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

}
