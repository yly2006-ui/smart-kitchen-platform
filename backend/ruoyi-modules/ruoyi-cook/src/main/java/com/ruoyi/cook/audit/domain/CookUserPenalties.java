package com.ruoyi.cook.audit.domain;

import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 用户处罚对象 cook_user_penalties
 * 
 * @author ruoyi
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CookUserPenalties implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** id */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    private Long id;

    /** user_id */
    @Excel(name = "user_id", cellType = ColumnType.NUMERIC)
    private Long userId;

    /** penalty_type */
    @Excel(name = "penalty_type")
    private String penaltyType;

    /** reason */
    @Excel(name = "reason")
    private String reason;

    /** start_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "start_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date startAt;

    /** end_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "end_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date endAt;

    /** operator_id */
    @Excel(name = "operator_id", cellType = ColumnType.NUMERIC)
    private Long operatorId;

    /** created_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /** updated_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "updated_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

}
