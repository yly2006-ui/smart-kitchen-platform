package com.ruoyi.cook.group.domain;

import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import lombok.Data;

/**
 * 群组公告实体类
 * 对应 cook_group_notices 表，存储群组内发布的公告内容
 */
@Data
@TableName("cook_group_notices")
public class CookGroupNotices implements java.io.Serializable
{
    private static final long serialVersionUID = 1L;

    /** 公告ID */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属群组ID */
    @Excel(name = "group_id", cellType = ColumnType.NUMERIC)
    private Long groupId;

    /** 公告标题 */
    @Excel(name = "title")
    private String title;

    /** 公告内容 */
    @Excel(name = "content")
    private String content;

    /** 发布人用户ID */
    @Excel(name = "publisher_id", cellType = ColumnType.NUMERIC)
    private Long publisherId;

    /** 发布人角色 */
    @Excel(name = "publisher_role")
    private String publisherRole;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "updated_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    /** 删除时间（软删除标记） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "deleted_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date deletedAt;
}
