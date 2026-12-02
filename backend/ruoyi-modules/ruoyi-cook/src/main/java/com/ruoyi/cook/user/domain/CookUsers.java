package com.ruoyi.cook.user.domain;

import java.util.Date;
import java.time.LocalDate;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import com.baomidou.mybatisplus.annotation.IdType;      // 新增
import com.baomidou.mybatisplus.annotation.TableId;    // 新增
import com.baomidou.mybatisplus.annotation.TableName;  // 新增
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 普通用户对象 cook_users
 * 
 * @author ruoyi
 */
@Data
@EqualsAndHashCode(callSuper = false)
@TableName("cook_users")          // 新增：显式声明表名
public class CookUsers
{
    private static final long serialVersionUID = 1L;

    /** id */
    @TableId(type = IdType.AUTO)  // 新增：主键自增
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    private Long id;


    /** phone */
    @Excel(name = "phone")
    private String phone;

    /** password_hash */
    @Excel(name = "password_hash")
    private String passwordHash;

    /** nickname */
    @Excel(name = "nickname")
    private String nickname;

    /** avatar_url */
    @Excel(name = "avatar_url")
    private String avatarUrl;

    /** gender */
    @Excel(name = "gender")
    private String gender;

    /** birthday */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "birthday", width = 30, dateFormat = "yyyy-MM-dd")
    private LocalDate birthday;

    /** region */
    @Excel(name = "region")
    private String region;

    /** bio */
    @Excel(name = "bio")
    private String bio;

    /** status */
    @Excel(name = "status")
    private String status;

    /** interest_tags_json */
    @Excel(name = "interest_tags_json")
    private String interestTagsJson;

    /** oauth_accounts_json */
    @Excel(name = "oauth_accounts_json")
    private String oauthAccountsJson;

    /** stats_json */
    @Excel(name = "stats_json")
    private String statsJson;

    /** created_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /** updated_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "updated_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    /** deleted_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "deleted_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date deletedAt;

}
