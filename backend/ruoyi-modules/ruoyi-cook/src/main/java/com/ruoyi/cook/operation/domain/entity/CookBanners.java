package com.ruoyi.cook.operation.domain.entity;

import java.util.Date;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@TableName("cook_banners")
public class CookBanners
{
    @Schema(description = "轮播图ID")
    @Excel(name = "轮播图ID", cellType = ColumnType.NUMERIC)
    @TableId(type = IdType.AUTO)
    private Long id;

    @Schema(description = "轮播图标题")
    @Excel(name = "标题")
    private String title;

    @Schema(description = "轮播图副标题/描述文案")
    @Excel(name = "副标题")
    private String subtitle;

    @Schema(description = "图片媒体ID，前端需调媒体模块查询接口获取实际图片URL")
    @Excel(name = "图片媒体ID", cellType = ColumnType.NUMERIC)
    private Long imageMediaId;

    @Schema(description = "跳转类型：recipe-菜谱详情，category-菜谱分类，topic-菜谱专题，ai-AI营养师，community-社区广场，link-外部链接")
    @Excel(name = "跳转类型")
    private String jumpType;

    @Schema(description = "跳转目标：菜谱ID、分类编码、专题标识或外部URL")
    @Excel(name = "跳转目标")
    private String jumpTarget;

    @Schema(description = "排序号，数字越小越靠前")
    @Excel(name = "排序序号", cellType = ColumnType.NUMERIC)
    private Integer sortNo;

    @Schema(description = "状态：offline-下架，online-上架")
    @Excel(name = "状态")
    private String status;

    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "开始时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date startAt;

    @Schema(description = "结束时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "结束时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date endAt;

    @Schema(description = "曝光次数")
    @Excel(name = "曝光次数", cellType = ColumnType.NUMERIC)
    private Integer exposureCount;

    @Schema(description = "点击次数")
    @Excel(name = "点击次数", cellType = ColumnType.NUMERIC)
    private Integer clickCount;

    @Schema(description = "创建时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "创建时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    @Schema(description = "更新时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "更新时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    @Schema(description = "删除时间（软删除）")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "删除时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date deletedAt;
}
