package com.ruoyi.cook.interaction.domain;

import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 评论实体
 * 对应 cook_comments 表，存储用户对菜品/内容的评论，支持层级回复（parent_id）
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CookComments
{
    private static final long serialVersionUID = 1L;

    /** id */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 目标类型（如 recipe: 菜品） */
    @Excel(name = "target_type")
    private String targetType;

    /** 目标ID，关联的具体内容 ID */
    @Excel(name = "target_id", cellType = ColumnType.NUMERIC)
    private Long targetId;

    /** 评论用户ID */
    @Excel(name = "user_id", cellType = ColumnType.NUMERIC)
    private Long userId;

    /** 父评论ID，支持楼层内回复 */
    @Excel(name = "parent_id", cellType = ColumnType.NUMERIC)
    private Long parentId;

    /** 评论内容 */
    @Excel(name = "content")
    private String content;

    /** 点赞数 */
    @Excel(name = "like_count", cellType = ColumnType.NUMERIC)
    private Integer likeCount;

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

    /** 删除时间（逻辑删除） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "deleted_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date deletedAt;

}
