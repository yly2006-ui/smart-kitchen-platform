package com.ruoyi.cook.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.cook.common.security.CookSecurityHelper;
import com.ruoyi.cook.community.domain.CookPosts;
import com.ruoyi.cook.community.domain.vo.CookCommentVO;
import com.ruoyi.cook.community.mapper.CookPostsMapper;
import com.ruoyi.cook.community.service.ICookCommentService;
import com.ruoyi.cook.interaction.domain.CookComments;
import com.ruoyi.cook.interaction.domain.CookContentInteractions;
import com.ruoyi.cook.interaction.mapper.CookContentInteractionsMapper;
import com.ruoyi.cook.interaction.mapper.CookCommentsMapper;
import com.ruoyi.cook.recipe.domain.CookRecipes;
import com.ruoyi.cook.recipe.mapper.CookRecipesMapper;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 评论 Service 实现
 * 支持评论分页查询（顶级评论 + 回复嵌套）、创建、软删除，含用户校验和时间格式化
 */
@Service
public class CookCommentServiceImpl extends ServiceImpl<CookCommentsMapper, CookComments> implements ICookCommentService {

    @Autowired
    private CookUsersMapper cookUsersMapper;

    @Autowired
    private CookPostsMapper cookPostsMapper;

    @Autowired
    private CookRecipesMapper cookRecipesMapper;

    @Autowired
    private CookContentInteractionsMapper cookContentInteractionsMapper;

    @Override
    /**
     * 分页查询评论：先查顶级评论 → 查回复按 parentId 分组嵌套 → 标记是否目标作者
     */
    public IPage<CookCommentVO> pageComments(String targetType, Long targetId, Integer pageNum, Integer pageSize) {
        Long targetAuthorId = getTargetAuthorId(targetType, targetId);

        // 分页查顶级评论（parentId 为 null 的评论）
        Page<CookComments> topPage = new Page<>(pageNum, pageSize);
        lambdaQuery()
                .eq(CookComments::getTargetType, targetType)
                .eq(CookComments::getTargetId, targetId)
                .isNull(CookComments::getParentId)
                .isNull(CookComments::getDeletedAt)
                .orderByDesc(CookComments::getCreatedAt)
                .page(topPage);

        List<CookComments> topRecords = topPage.getRecords();
        if (topRecords.isEmpty()) {
            return new Page<>(topPage.getCurrent(), topPage.getSize(), topPage.getTotal());
        }

        // 查回复：parentId 在顶级评论 ID 集合内，按时间升序
        Set<Long> topIds = topRecords.stream().map(CookComments::getId).collect(Collectors.toSet());
        List<CookComments> replyRecords = lambdaQuery()
                .eq(CookComments::getTargetType, targetType)
                .eq(CookComments::getTargetId, targetId)
                .in(CookComments::getParentId, topIds)
                .isNull(CookComments::getDeletedAt)
                .orderByAsc(CookComments::getCreatedAt)
                .list();

        // 收集所有评论用户ID，批量查询用户信息
        Set<Long> allUserIds = new HashSet<>();
        topRecords.forEach(c -> allUserIds.add(c.getUserId()));
        replyRecords.forEach(c -> allUserIds.add(c.getUserId()));

        Map<Long, CookUsers> userMap = cookUsersMapper.selectBatchIds(allUserIds)
                .stream().collect(Collectors.toMap(CookUsers::getId, u -> u));

        // 回复按 parentId 分组，便于嵌套到对应顶级评论下
        Map<Long, List<CookCommentVO>> replyMap = replyRecords.stream()
                .collect(Collectors.groupingBy(CookComments::getParentId,
                        Collectors.mapping(r -> toVO(r, userMap, targetAuthorId), Collectors.toList())));

        // 组装：顶级评论挂载回复列表
        IPage<CookCommentVO> voPage = new Page<>(topPage.getCurrent(), topPage.getSize(), topPage.getTotal());
        List<CookCommentVO> records = topRecords.stream()
                .map(c -> {
                    CookCommentVO vo = toVO(c, userMap, targetAuthorId);
                    vo.setReplies(replyMap.getOrDefault(c.getId(), List.of()));
                    return vo;
                })
                .collect(Collectors.toList());

        // 标记当前用户已点赞的评论
        Long currentUserId = SecurityUtils.getUserId();
        if (currentUserId != null && !records.isEmpty()) {
            Set<Long> allCommentIds = new HashSet<>();
            for (CookCommentVO vo : records) {
                allCommentIds.add(vo.getId());
                if (vo.getReplies() != null) {
                    vo.getReplies().forEach(r -> allCommentIds.add(r.getId()));
                }
            }
            List<CookContentInteractions> likes = cookContentInteractionsMapper.selectList(
                    new LambdaQueryWrapper<CookContentInteractions>()
                            .eq(CookContentInteractions::getUserId, currentUserId)
                            .eq(CookContentInteractions::getTargetType, "comment")
                            .eq(CookContentInteractions::getActionType, "like")
                            .eq(CookContentInteractions::getStatus, "active")
                            .in(CookContentInteractions::getTargetId, allCommentIds));
            Set<Long> likedIds = likes.stream()
                    .map(CookContentInteractions::getTargetId)
                    .collect(Collectors.toSet());
            for (CookCommentVO vo : records) {
                if (likedIds.contains(vo.getId())) {
                    vo.setIsLiked(true);
                }
                if (vo.getReplies() != null) {
                    for (CookCommentVO reply : vo.getReplies()) {
                        if (likedIds.contains(reply.getId())) {
                            reply.setIsLiked(true);
                        }
                    }
                }
            }
        }

        voPage.setRecords(records);
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    /**
     * 创建评论：写入评论表 + 目标 comment_count +1，含内容校验
     */
    public Long createComment(String targetType, Long targetId, String content, Long parentId) {
        Long userId = requireUserId();

        // 禁言检查
        CookUsers user = cookUsersMapper.selectById(userId);
        if (user != null && "muted".equals(user.getStatus())) {
            throw new ServiceException("您已被禁言，无法发表评论");
        }

        if (content == null || content.trim().isEmpty()) {
            throw new ServiceException("评论内容不能为空");
        }
        if (content.trim().length() > 1000) {
            throw new ServiceException("评论内容不能超过1000个字符");
        }

        CookComments comment = new CookComments();
        comment.setTargetType(targetType);
        comment.setTargetId(targetId);
        comment.setUserId(userId);
        comment.setParentId(parentId);
        comment.setContent(content);
        comment.setStatus("normal");
        comment.setLikeCount(0);
        comment.setCreatedAt(new Date());
        baseMapper.insert(comment);

        incrementCommentCount(targetType, targetId, 1);
        return comment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    /**
     * 删除评论：校验归属人 → 软删除 → 目标 comment_count -1
     */
    public void deleteComment(Long commentId) {
        CookComments comment = baseMapper.selectById(commentId);
        if (comment == null || comment.getDeletedAt() != null) {
            throw new ServiceException("评论不存在");
        }
        Long userId = requireUserId();
        if (!userId.equals(comment.getUserId())) {
            throw new ServiceException("只能删除自己的评论");
        }

        comment.setDeletedAt(new Date());
        baseMapper.updateById(comment);

        incrementCommentCount(comment.getTargetType(), comment.getTargetId(), -1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    /**
     * 管理端标记评论违规：不校验归属人 → status 置为 rejected → 不修改 comment_count
     */
    public void deleteCommentAdmin(Long commentId) {
        CookComments comment = baseMapper.selectById(commentId);
        if (comment == null || comment.getDeletedAt() != null) {
            throw new ServiceException("评论不存在");
        }

        comment.setStatus("rejected");
        baseMapper.updateById(comment);
    }

    // ===== 点赞/取消点赞 =====

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeComment(Long commentId) {
        toggleCommentLike(commentId, true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikeComment(Long commentId) {
        toggleCommentLike(commentId, false);
    }

    private void toggleCommentLike(Long commentId, boolean active) {
        Long userId = requireUserId();

        CookComments comment = baseMapper.selectById(commentId);
        if (comment == null || comment.getDeletedAt() != null) {
            throw new ServiceException("评论不存在");
        }

        if (active) {
            try {
                CookContentInteractions record = new CookContentInteractions();
                record.setUserId(userId);
                record.setTargetId(commentId);
                record.setTargetType("comment");
                record.setActionType("like");
                record.setStatus("active");
                record.setCreatedAt(new Date());
                record.setUpdatedAt(new Date());
                cookContentInteractionsMapper.insert(record);
                incrementCommentLikeCount(commentId, 1);
            } catch (DuplicateKeyException e) {
                boolean reactivated = cookContentInteractionsMapper.update(null,
                        new LambdaUpdateWrapper<CookContentInteractions>()
                                .eq(CookContentInteractions::getUserId, userId)
                                .eq(CookContentInteractions::getTargetId, commentId)
                                .eq(CookContentInteractions::getTargetType, "comment")
                                .eq(CookContentInteractions::getActionType, "like")
                                .eq(CookContentInteractions::getStatus, "inactive")
                                .set(CookContentInteractions::getStatus, "active")
                                .set(CookContentInteractions::getUpdatedAt, new Date())) > 0;
                if (reactivated) {
                    incrementCommentLikeCount(commentId, 1);
                }
            }
        } else {
            boolean deactivated = cookContentInteractionsMapper.update(null,
                    new LambdaUpdateWrapper<CookContentInteractions>()
                            .eq(CookContentInteractions::getUserId, userId)
                            .eq(CookContentInteractions::getTargetId, commentId)
                            .eq(CookContentInteractions::getTargetType, "comment")
                            .eq(CookContentInteractions::getActionType, "like")
                            .eq(CookContentInteractions::getStatus, "active")
                            .set(CookContentInteractions::getStatus, "inactive")
                            .set(CookContentInteractions::getUpdatedAt, new Date())) > 0;
            if (deactivated) {
                incrementCommentLikeCount(commentId, -1);
            }
        }
    }

    private void incrementCommentLikeCount(Long commentId, int delta) {
        baseMapper.update(null, new LambdaUpdateWrapper<CookComments>()
                .eq(CookComments::getId, commentId)
                .setSql("like_count = GREATEST(COALESCE(like_count, 0) + " + delta + ", 0)"));
    }

    /**
     * 评论实体转VO：填充用户昵称/头像、相对时间、是否目标作者标识
     */
    private CookCommentVO toVO(CookComments entity, Map<Long, CookUsers> userMap, Long targetAuthorId) {
        CookCommentVO vo = new CookCommentVO();
        vo.setId(entity.getId());
        vo.setUserId(entity.getUserId());
        vo.setParentId(entity.getParentId());
        vo.setStatus(entity.getStatus());
        vo.setContent(entity.getContent());
        vo.setLikeCount(entity.getLikeCount());
        vo.setIsLiked(false);
        vo.setTimeText(formatTimeAgo(entity.getCreatedAt()));
        vo.setIsAuthor(targetAuthorId != null && targetAuthorId.equals(entity.getUserId()));

        CookUsers user = userMap.get(entity.getUserId());
        if (user != null) {
            vo.setUserName(user.getNickname());
            vo.setUserAvatar(user.getAvatarUrl());
        }
        return vo;
    }

    /**
     * 根据目标类型获取目标作者ID
     * post → CookPosts.userId，recipe → CookRecipes.authorId
     */
    private Long getTargetAuthorId(String targetType, Long targetId) {
        if ("post".equals(targetType)) {
            CookPosts post = cookPostsMapper.selectById(targetId);
            return post != null ? post.getUserId() : null;
        }
        if ("recipe".equals(targetType)) {
            CookRecipes recipe = cookRecipesMapper.selectById(targetId);
            return recipe != null ? recipe.getAuthorId() : null;
        }
        return null;
    }

    /**
     * 递增/递减目标的 comment_count
     * delta=1 加1，delta=-1 减1
     */
    private void incrementCommentCount(String targetType, Long targetId, int delta) {
        if ("post".equals(targetType)) {
            cookPostsMapper.update(null, new LambdaUpdateWrapper<CookPosts>()
                    .eq(CookPosts::getId, targetId)
                    .setSql("comment_count = GREATEST(COALESCE(comment_count, 0) + " + delta + ", 0)"));
        }
        else if ("recipe".equals(targetType)) {
            cookRecipesMapper.update(null, new LambdaUpdateWrapper<CookRecipes>()
                    .eq(CookRecipes::getId, targetId)
                    .setSql("comment_count = GREATEST(COALESCE(comment_count, 0) + " + delta + ", 0)"));
        }
    }

    /**
     * Date 转相对时间文案（刚刚/N分钟前/N小时前/N天前/N个月前/N年前）
     */
    private String formatTimeAgo(Date date) {
        if (date == null) return "";
        LocalDateTime then = date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime();
        LocalDateTime now = LocalDateTime.now();
        Duration d = Duration.between(then, now);

        long seconds = d.getSeconds();
        if (seconds < 60) return "刚刚";
        long minutes = seconds / 60;
        if (minutes < 60) return minutes + "分钟前";
        long hours = minutes / 60;
        if (hours < 24) return hours + "小时前";
        long days = hours / 24;
        if (days < 30) return days + "天前";
        long months = days / 30;
        if (months < 12) return months + "个月前";
        return (months / 12) + "年前";
    }

    private Long requireUserId() {
        return CookSecurityHelper.requireUserId();
    }
}
