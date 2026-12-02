package com.ruoyi.cook.community.domain;

import java.util.Date;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.ruoyi.common.core.annotation.Excel;
import com.ruoyi.common.core.annotation.Excel.ColumnType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 社区动态对象 cook_posts
 * 
 * @author ruoyi
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class CookPosts
{
    private static final long serialVersionUID = 1L;

    /** 帖子主键ID */
    @Excel(name = "id", cellType = ColumnType.NUMERIC)
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 发帖用户ID */
    @Excel(name = "user_id", cellType = ColumnType.NUMERIC)
    private Long userId;

    /** 菜谱ID */
    @Excel(name = "recipe_id", cellType = ColumnType.NUMERIC)
    private Long recipeId;

    /** 动态文本内容 */
    @Excel(name = "content")
    private String content;

    /** 媒体资源ID列表(JSON数组) */
    @Excel(name = "media_ids_json")
    private String mediaIdsJson;

    /** 话题标签中文名列表(JSON数组) */
    @Excel(name = "topics_json")
    @TableField("topics_json")
    private String topicsJson;

    /** 位置名称 */
    @Excel(name = "位置名称")
    private String location;

    /** 关联菜谱ID */
    @Excel(name = "关联菜谱ID", cellType = ColumnType.NUMERIC)
    private Long relatedRecipeId;

    /** 来源类型：normal普通动态、checkin打卡、homework交作业 */
    @Excel(name = "来源类型：normal普通动态、checkin打卡、homework交作业")
    private String sourceType;

    /** 位置信息(JSON) */
    @Excel(name = "location_json")
    private String locationJson;

    /** 可见性：public公开、private私密、friends仅好友 */
    @Excel(name = "visibility")
    private String visibility;

    /** 状态：pending待审核、published已发布、rejected已驳回 */
    @Excel(name = "status")
    private String status;

    /** 审核驳回原因 */
    @Excel(name = "审核驳回原因")
    private String rejectReason;

    /** 屏蔽原因 */
    @Excel(name = "屏蔽原因")
    private String blockReason;

    /** 屏蔽处理方式：block仅屏蔽、warn屏蔽并警告、mute屏蔽并禁言 */
    @Excel(name = "屏蔽处理方式：block仅屏蔽、warn屏蔽并警告、mute屏蔽并禁言")
    private String blockAction;

    /** 点赞数 */
    @Excel(name = "like_count", cellType = ColumnType.NUMERIC)
    private Integer likeCount;

    /** 收藏数 */
    @Excel(name = "favorite_count", cellType = ColumnType.NUMERIC)
    private Integer favoriteCount;

    /** 评论数 */
    @Excel(name = "comment_count", cellType = ColumnType.NUMERIC)
    private Integer commentCount;

    /** 审核通过发布时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "审核通过发布时间", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date publishedAt;

    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "created_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date createdAt;

    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "updated_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date updatedAt;

    /** 删除时间（软删除标记） */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @Excel(name = "deleted_at", width = 30, dateFormat = "yyyy-MM-dd HH:mm:ss")
    private Date deletedAt;

}
