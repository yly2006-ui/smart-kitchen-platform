package com.ruoyi.cook.community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.cook.community.domain.vo.CookCommentVO;

/**
 * 评论服务接口
 */
public interface ICookCommentService {
    /**
     * 分页查询评论列表（顶级评论 + 回复嵌套）
     *
     * @param targetType 目标类型：post-动态，recipe-菜谱
     * @param targetId   目标ID
     * @param pageNum    页码
     * @param pageSize   每页条数
     * @return 分页评论视图对象
     */
    IPage<CookCommentVO> pageComments(String targetType, Long targetId, Integer pageNum, Integer pageSize);

    /**
     * 创建评论
     *
     * @param targetType 目标类型
     * @param targetId   目标ID
     * @param content    评论内容
     * @param parentId   父评论ID（回复时传，顶级评论传null）
     * @return 新评论ID
     */
    Long createComment(String targetType, Long targetId, String content, Long parentId);

    /**
     * 删除评论（软删除，仅评论作者可删）
     *
     * @param commentId 评论ID
     */
    void deleteComment(Long commentId);

    /**
     * 管理端删除评论（软删除，无归属人校验）
     *
     * @param commentId 评论ID
     */
    void deleteCommentAdmin(Long commentId);

    /**
     * 点赞评论
     *
     * @param commentId 评论ID
     */
    void likeComment(Long commentId);

    /**
     * 取消点赞评论
     *
     * @param commentId 评论ID
     */
    void unlikeComment(Long commentId);
}
