package com.ruoyi.cook.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.cook.community.domain.CookPosts;
import com.ruoyi.cook.community.dto.PostAuditRequest;
import com.ruoyi.cook.community.mapper.CookPostsMapper;
import com.ruoyi.cook.community.service.ICookPostAuditService;
import com.ruoyi.cook.community.vo.PostAuditVO;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
@RequiredArgsConstructor
public class CookPostAuditServiceImpl implements ICookPostAuditService {

    private final CookPostsMapper cookPostsMapper;
    private final CookUsersMapper cookUsersMapper;

    @Override
    public IPage<PostAuditVO> pageAuditPosts(String status, String keyword, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<CookPosts> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(status != null && !status.isEmpty(), CookPosts::getStatus, status);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                .like(CookPosts::getContent, keyword)
                .or()
                .apply("user_id IN (SELECT id FROM cook_users WHERE nickname LIKE {0})", "%" + keyword + "%")
            );
        }
        wrapper.isNull(CookPosts::getDeletedAt);
        wrapper.orderByDesc(CookPosts::getCreatedAt);

        Page<CookPosts> page = new Page<>(pageNum, pageSize);
        IPage<CookPosts> postPage = cookPostsMapper.selectPage(page, wrapper);

        return postPage.convert(this::convertToVO);
    }

    @Override
    public PostAuditVO getAuditPostDetail(Long id) {
        CookPosts post = cookPostsMapper.selectById(id);
        if (post == null || post.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }
        return convertToVO(post);
    }

    @Override
    public void approvePost(Long id) {
        CookPosts post = cookPostsMapper.selectById(id);
        if (post == null || post.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }

        post.setStatus("published");
        post.setPublishedAt(new Date());
        post.setUpdatedAt(new Date());
        cookPostsMapper.updateById(post);
    }

    @Override
    public void blockPost(Long id, PostAuditRequest request) {
        CookPosts post = cookPostsMapper.selectById(id);
        if (post == null || post.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }

        post.setStatus("rejected");  // 统一使用 rejected 表示已驳回
        post.setRejectReason(request.getReason());
        post.setUpdatedAt(new Date());
        cookPostsMapper.updateById(post);
    }

    @Override
    public void restorePost(Long id) {
        CookPosts post = cookPostsMapper.selectById(id);
        if (post == null || post.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }

        post.setStatus("published");
        post.setBlockReason(null);
        post.setBlockAction(null);
        post.setUpdatedAt(new Date());
        cookPostsMapper.updateById(post);
    }

    private PostAuditVO convertToVO(CookPosts post) {
        CookUsers user = cookUsersMapper.selectById(post.getUserId());

        return PostAuditVO.builder()
                .id(post.getId())
                .userId(post.getUserId())
                .nickname(user != null ? user.getNickname() : null)
                .avatarUrl(user != null ? user.getAvatarUrl() : null)
                .content(post.getContent())
                .mediaIdsJson(post.getMediaIdsJson())
                .topicsJson(post.getTopicsJson())
                .location(post.getLocation())
                .relatedRecipeId(post.getRelatedRecipeId())
                .sourceType(post.getSourceType())
                .visibility(post.getVisibility())
                .status(post.getStatus())
                .rejectReason(post.getRejectReason())
                .blockReason(post.getBlockReason())
                .blockAction(post.getBlockAction())
                .createdAt(post.getCreatedAt())
                .updatedAt(post.getUpdatedAt())
                .likeCount(post.getLikeCount() != null ? post.getLikeCount().longValue() : 0L)
                .commentCount(post.getCommentCount() != null ? post.getCommentCount().longValue() : 0L)
                .build();
    }
}