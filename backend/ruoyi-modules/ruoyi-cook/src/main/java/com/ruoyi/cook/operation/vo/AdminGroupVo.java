package com.ruoyi.cook.operation.vo;

import java.util.Date;
import java.util.List;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.cook.message.vo.GroupNoticeVo;
import lombok.Data;

/**
 * 管理端群组视图对象。
 */
@Data
public class AdminGroupVo
{
    private Long id;
    private String groupNo;
    private Long ownerId;
    private String ownerNickname;
    private Long conversationId;
    private String name;
    private String icon;
    private String color;
    private String intro;
    /** 最新群公告内容（SQL 子查询返回） */
    private String notice;
    private String status;
    private String warnStatus;
    private Long memberCount;
    private Long messageCount;
    private Long noticeCount;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createdAt;
    private List<AdminGroupMemberVo> members;

    private List<GroupNoticeVo> notices;
}
