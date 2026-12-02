package com.ruoyi.cook.audit.domain;

import java.io.Serializable;
import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 每日统计对象 cook_daily_statistics
 * 
 * @author ruoyi
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CookDailyStatistics implements Serializable
{
    private static final long serialVersionUID = 1L;

    /** id */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    private Long id;

    /** stat_date */
    @JsonFormat(pattern = "yyyy-MM-dd")
    @Excel(name = "stat_date", width = 30, dateFormat = "yyyy-MM-dd")
    private Date statDate;

    /** metric_json */
    @Excel(name = "metric_json")
    private String metricJson;

    /** created_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /** updated_at */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "updated_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

}
