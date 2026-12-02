package com.ruoyi.cook.auth.domain;

import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 短信验证码对象 cook_verification_codes
 * 
 * @author ruoyi
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CookVerificationCodes implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** id */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    private Long id;

    /** phone */
    @Excel(name = "phone")
    private String phone;

    /** scene */
    @Excel(name = "scene")
    private String scene;

    /** code */
    @Excel(name = "code")
    private String code;

    /** expires_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "expires_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date expiresAt;

    /** used_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "used_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date usedAt;

    /** error_count */
    @Excel(name = "error_count", cellType = ColumnType.NUMERIC)
    private Integer errorCount;

    /** created_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /** updated_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "updated_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

}
