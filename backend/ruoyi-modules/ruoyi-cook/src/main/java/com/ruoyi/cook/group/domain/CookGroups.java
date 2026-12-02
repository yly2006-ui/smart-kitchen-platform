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
 * 菜谱群组实体类
 * 对应 cook_groups 表，存储烹饪群组的基本信息
 */
@Data
@TableName("cook_groups")
public class CookGroups implements java.io.Serializable
{
    private static final long serialVersionUID = 1L;

    /** 群组ID */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 群组编号(G20260001...) */
    @Excel(name = "group_no")
    private String groupNo;

    /** 群主用户ID */
    @Excel(name = "owner_id", cellType = ColumnType.NUMERIC)
    private Long ownerId;

    /** 关联会话ID */
    @Excel(name = "conversation_id", cellType = ColumnType.NUMERIC)
    private Long conversationId;

    /** 群组名称 */
    @Excel(name = "name")
    private String name;

    /** 群头像图标（emoji） */
    @Excel(name = "icon")
    private String icon;

    /** 群头像背景色（hex） */
    @Excel(name = "color")
    private String color;

    /** 群简介 */
    @Excel(name = "intro")
    private String intro;

    /** 群组状态（正常/禁用等） */
    @Excel(name = "status")
    private String status;

    /** 警告状态：normal-正常，warned-已警告 */
    @Excel(name = "warn_status")
    private String warnStatus;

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
