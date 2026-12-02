package com.ruoyi.cook.message.domain;

import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import lombok.Data;

/**
 * 会话表 - 存储私聊和群聊的会话信息
 */
@Data
@TableName("cook_conversations")
public class CookConversations implements java.io.Serializable
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会话类型：single单聊、group群聊 */
    @Excel(name = "type")
    private String type;

    /** 单聊时的目标用户ID（仅单聊使用） */
    @Excel(name = "target_id", cellType = ColumnType.NUMERIC)
    private Long targetId;

    /** 最后一条消息ID */
    @Excel(name = "last_message_id", cellType = ColumnType.NUMERIC)
    private Long lastMessageId;

    /** 最后一条消息预览 */
    @Excel(name = "last_message_preview")
    private String lastMessagePreview;

    /** 最后消息时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "last_message_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date lastMessageAt;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "updated_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    /** 删除时间（软删除） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "deleted_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date deletedAt;

}
