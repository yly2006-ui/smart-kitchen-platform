package com.ruoyi.cook.media.domain;

import java.util.Date;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 上传资源对象 cook_media_assets
 */
@Data
@TableName("cook_media_assets")
public class CookMediaAssets
{
    @Schema(description = "媒体ID")
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    @TableId
    private Long id;

    @Schema(description = "上传用户ID")
    @Excel(name = "owner_id", cellType = ColumnType.NUMERIC)
    private Long ownerId;

    @Schema(description = "业务类型：banner/recipe/avatar等")
    @Excel(name = "biz_type")
    private String bizType;

    @Schema(description = "文件类型：image/video")
    @Excel(name = "file_type")
    private String fileType;

    @Schema(description = "原始文件名")
    @Excel(name = "original_name")
    private String originalName;

    @Schema(description = "文件访问URL")
    @Excel(name = "url")
    private String url;

    @Schema(description = "视频HLS地址")
    @Excel(name = "hls_url")
    private String hlsUrl;

    @Schema(description = "状态：ready/processing/failed")
    @Excel(name = "status")
    private String status;

    @Schema(description = "文件大小（字节）")
    @Excel(name = "size_bytes", cellType = ColumnType.NUMERIC)
    private Long sizeBytes;

    @Schema(description = "扩展元数据JSON")
    @Excel(name = "metadata_json")
    private String metadataJson;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "updated_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @Schema(description = "删除时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Excel(name = "deleted_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date deletedAt;
}
