package com.ruoyi.cook.checkin.domain;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;

/**
 * 打卡记录对象 cook_checkins
 * 
 * @author ruoyi
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CookCheckins implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** id */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    private Long id;

    /** user_id */
    @Excel(name = "user_id", cellType = ColumnType.NUMERIC)
    private Long userId;

    /** recipe_id */
    @Excel(name = "recipe_id", cellType = ColumnType.NUMERIC)
    private Long recipeId;

    /** generated_post_id */
    @Excel(name = "generated_post_id", cellType = ColumnType.NUMERIC)
    private Long generatedPostId;

    /** checkin_date */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "checkin_date", width = 30, dateFormat = "yyyy-MM-dd")
    private Date checkinDate;

    /** content */
    @Excel(name = "content")
    private String content;

    /** media_ids_json */
    @Excel(name = "media_ids_json")
    private String mediaIdsJson;

    /** source_json */
    @Excel(name = "source_json")
    private String sourceJson;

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
