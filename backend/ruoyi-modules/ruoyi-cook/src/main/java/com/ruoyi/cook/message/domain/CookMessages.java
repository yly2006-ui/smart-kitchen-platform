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
 * 消息表 - 存储私聊和群聊的消息记录
 */
@Data
@TableName("cook_messages")
public class CookMessages implements java.io.Serializable
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属会话ID */
    @Excel(name = "conversation_id", cellType = ColumnType.NUMERIC)
    private Long conversationId;

    /** 发送者用户ID */
    @Excel(name = "sender_id", cellType = ColumnType.NUMERIC)
    private Long senderId;

    /** 消息类型：text文本 */
    @Excel(name = "message_type")
    private String messageType;

    /** 消息内容JSON */
    @Excel(name = "content_json")
    private String contentJson;

    /** 消息状态：normal正常 */
    @Excel(name = "status")
    private String status;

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
