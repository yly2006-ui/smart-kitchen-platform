package com.ruoyi.cook.audit.domain;

import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 后台操作日志对象 cook_admin_operation_logs
 * 
 * @author ruoyi
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CookAdminOperationLogs implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** id */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    private Long id;

    /** admin_id */
    @Excel(name = "admin_id", cellType = ColumnType.NUMERIC)
    private Long adminId;

    /** biz_type */
    @Excel(name = "biz_type")
    private String bizType;

    /** biz_id */
    @Excel(name = "biz_id", cellType = ColumnType.NUMERIC)
    private Long bizId;

    /** action */
    @Excel(name = "action")
    private String action;

    /** before_json */
    @Excel(name = "before_json")
    private String beforeJson;

    /** after_json */
    @Excel(name = "after_json")
    private String afterJson;

    /** remark */
    @Excel(name = "remark")
    private String remark;

    /** created_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

}
