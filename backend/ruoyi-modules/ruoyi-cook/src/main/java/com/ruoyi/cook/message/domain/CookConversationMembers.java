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
 * 会话成员表 - 记录每个会话的参与成员及其状态
 */
@Data
@TableName("cook_conversation_members")
public class CookConversationMembers implements java.io.Serializable
{
    private static final long serialVersionUID = 1L;

    /** 主键ID */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 会话ID */
    @Excel(name = "conversation_id", cellType = ColumnType.NUMERIC)
    private Long conversationId;

    /** 用户ID */
    @Excel(name = "user_id", cellType = ColumnType.NUMERIC)
    private Long userId;

    /** 成员角色：member普通、admin管理员、owner群主 */
    @Excel(name = "role")
    private String role;

    /** 成员状态：normal正常、left已退出、removed已移除 */
    @Excel(name = "成员状态：normal正常、left已退出、removed已移除")
    private String status;

    /** 未读消息数 */
    @Excel(name = "unread_count", cellType = ColumnType.NUMERIC)
    private Integer unreadCount;

    /** 是否免打扰：0关闭、1开启 */
    @Excel(name = "is_muted", cellType = ColumnType.NUMERIC)
    private Integer isMuted;

    /** 是否置顶：0否、1是 */
    @Excel(name = "is_pinned", cellType = ColumnType.NUMERIC)
    private Integer isPinned;

    /** 最后已读消息ID */
    @Excel(name = "最后已读消息ID", cellType = ColumnType.NUMERIC)
    private Long lastReadMessageId;

    /** 加入会话时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "joined_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date joinedAt;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "updated_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

}
