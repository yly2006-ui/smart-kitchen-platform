
package com.ruoyi.cook.checkin.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.cook.checkin.dto.CheckinRequest;
import com.ruoyi.cook.checkin.service.ICookCheckinService;
import com.ruoyi.cook.checkin.vo.CheckinStatsVO;
import com.ruoyi.cook.checkin.vo.CheckinVO;
import com.ruoyi.cook.common.security.CookSecurityHelper;
import com.ruoyi.cook.community.domain.CookPosts;
import com.ruoyi.cook.community.mapper.CookPostsMapper;
import com.ruoyi.cook.community.service.ICookPostService;
import com.ruoyi.cook.recipe.domain.CookRecipes;
import com.ruoyi.cook.recipe.domain.CookRecipeVersions;
import com.ruoyi.cook.recipe.mapper.CookRecipesMapper;
import com.ruoyi.cook.recipe.mapper.CookRecipeVersionsMapper;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import com.ruoyi.common.core.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CookCheckinServiceImpl implements ICookCheckinService {

    private final CookPostsMapper cookPostsMapper;
    private final ICookPostService cookPostService;
    private final CookRecipesMapper cookRecipesMapper;
    private final CookRecipeVersionsMapper cookRecipeVersionsMapper;
    private final CookUsersMapper cookUsersMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public List<CheckinVO> getCheckinList() {
        Long userId = CookSecurityHelper.requireUserId();
        List<CookPosts> checkins = cookPostsMapper.selectList(
            new LambdaQueryWrapper<CookPosts>()
                .eq(CookPosts::getUserId, userId)
                .eq(CookPosts::getSourceType, "checkin")
                .eq(CookPosts::getStatus, "published")
                .isNull(CookPosts::getDeletedAt)
                .orderByDesc(CookPosts::getCreatedAt)
        );

        return checkins.stream()
            .map(this::convertToVO)
            .collect(Collectors.toList());
    }

    @Override
    public CheckinVO getCheckinDetail(Long postId) {
        log.info("查询打卡详情: postId={}", postId);
        
        List<CookPosts> posts = cookPostsMapper.selectList(
            new LambdaQueryWrapper<CookPosts>()
                .eq(CookPosts::getId, postId)
                .isNull(CookPosts::getDeletedAt)
        );
        
        log.info("查询结果数量: {}", posts.size());
        
        if (posts.isEmpty()) {
            throw new ServiceException("打卡记录不存在");
        }

        CookPosts post = posts.get(0);
        log.info("查询到动态: id={}, userId={}, sourceType={}", post.getId(), post.getUserId(), post.getSourceType());
        
        return convertToVO(post);
    }

    @Override
    @Transactional
    public CheckinVO updateCheckin(Long postId, CheckinRequest request) {
        Long userId = CookSecurityHelper.requireUserId();
        List<CookPosts> posts = cookPostsMapper.selectList(
            new LambdaQueryWrapper<CookPosts>()
                .eq(CookPosts::getId, postId)
                .isNull(CookPosts::getDeletedAt)
        );

        if (posts.isEmpty()) {
            throw new ServiceException("打卡记录不存在");
        }

        CookPosts post = posts.get(0);

        if (request.getNote() != null) {
            post.setContent(request.getNote());
        }

        if (request.getMediaIds() != null) {
            try {
                post.setMediaIdsJson(objectMapper.writeValueAsString(request.getMediaIds()));
            } catch (Exception e) {
                log.error("序列化 mediaIds 失败", e);
            }
        }

        post.setUpdatedAt(new Date());
        cookPostsMapper.updateById(post);

        log.info("用户更新打卡: userId={}, postId={}", userId, postId);
        return convertToVO(post);
    }

    @Override
    @Transactional
    public void deleteCheckin(Long postId) {
        Long userId = CookSecurityHelper.requireUserId();
        List<CookPosts> posts = cookPostsMapper.selectList(
            new LambdaQueryWrapper<CookPosts>()
                .eq(CookPosts::getId, postId)
                .isNull(CookPosts::getDeletedAt)
        );

        if (posts.isEmpty()) {
            throw new ServiceException("打卡记录不存在");
        }

        CookPosts post = posts.get(0);
        post.setDeletedAt(new Date());
        cookPostsMapper.updateById(post);

        log.info("用户删除打卡: userId={}, postId={}", userId, postId);
    }

    @Override
    public CheckinStatsVO getCheckinStats() {
        Long userId = CookSecurityHelper.requireUserId();
        CheckinStatsVO stats = new CheckinStatsVO();

        Long total = cookPostsMapper.selectCount(
            new LambdaQueryWrapper<CookPosts>()
                .eq(CookPosts::getUserId, userId)
                .eq(CookPosts::getSourceType, "checkin")
                .eq(CookPosts::getStatus, "published")
                .isNull(CookPosts::getDeletedAt)
        );
        stats.setTotalCheckins(total.intValue());

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_MONTH, 1);
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date monthStart = cal.getTime();

        Long monthCount = cookPostsMapper.selectCount(
            new LambdaQueryWrapper<CookPosts>()
                .eq(CookPosts::getUserId, userId)
                .eq(CookPosts::getSourceType, "checkin")
                .eq(CookPosts::getStatus, "published")
                .ge(CookPosts::getCreatedAt, monthStart)
                .isNull(CookPosts::getDeletedAt)
        );
        stats.setCurrentMonthCheckins(monthCount.intValue());

        stats.setConsecutiveDays(calculateConsecutiveDays(userId));

        return stats;
    }

    @Override
    public List<String> getCheckinCalendar(String yearMonth) {
        Long userId = CookSecurityHelper.requireUserId();
        String[] parts = yearMonth.split("-");
        int year = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]);

        Calendar cal = Calendar.getInstance();
        cal.set(year, month - 1, 1, 0, 0, 0);
        Date monthStart = cal.getTime();

        cal.set(year, month, 1, 0, 0, 0);
        cal.add(Calendar.SECOND, -1);
        Date monthEnd = cal.getTime();

        List<CookPosts> checkins = cookPostsMapper.selectList(
            new LambdaQueryWrapper<CookPosts>()
                .eq(CookPosts::getUserId, userId)
                .eq(CookPosts::getSourceType, "checkin")
                .eq(CookPosts::getStatus, "published")
                .between(CookPosts::getCreatedAt, monthStart, monthEnd)
                .isNull(CookPosts::getDeletedAt)
        );

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        return checkins.stream()
            .map(checkin -> sdf.format(checkin.getCreatedAt()))
            .distinct()
            .sorted()
            .collect(Collectors.toList());
    }

    private Integer calculateConsecutiveDays(Long userId) {
        int consecutiveDays = 0;
        Date today = new Date();

        while (true) {
            Date startOfDay = getStartOfDay(today);
            Date endOfDay = getEndOfDay(today);

            Long count = cookPostsMapper.selectCount(
                new LambdaQueryWrapper<CookPosts>()
                    .eq(CookPosts::getUserId, userId)
                    .eq(CookPosts::getSourceType, "checkin")
                    .eq(CookPosts::getStatus, "published")
                    .between(CookPosts::getCreatedAt, startOfDay, endOfDay)
                    .isNull(CookPosts::getDeletedAt)
            );

            if (count > 0) {
                consecutiveDays++;
                today = new Date(today.getTime() - 24 * 60 * 60 * 1000);
            } else {
                break;
            }
        }

        return consecutiveDays;
    }

    private Date getStartOfDay(Date date) {
        return new Date(date.getTime() - date.getHours() * 60 * 60 * 1000
            - date.getMinutes() * 60 * 1000 - date.getSeconds() * 1000);
    }

    private Date getEndOfDay(Date date) {
        return new Date(getStartOfDay(date).getTime() + 24 * 60 * 60 * 1000 - 1);
    }

    private CheckinVO convertToVO(CookPosts post) {
        CheckinVO vo = new CheckinVO();
        vo.setId(post.getId());
        vo.setUserId(post.getUserId());
        vo.setRecipeId(post.getRelatedRecipeId());
        vo.setNote(post.getContent());
        vo.setPostId(post.getId());
        vo.setCreatedAt(post.getCreatedAt());

        if (post.getMediaIdsJson() != null) {
            try {
                vo.setMediaIds(objectMapper.readValue(post.getMediaIdsJson(), new TypeReference<List<Long>>() {}));
            } catch (Exception e) {
                log.error("反序列化 mediaIds 失败", e);
            }
        }

        // 填充关联菜谱信息
        if (post.getRelatedRecipeId() != null) {
            try {
                CookRecipes recipe = cookRecipesMapper.selectById(post.getRelatedRecipeId());
                if (recipe != null && recipe.getCurrentVersionId() != null) {
                    CookRecipeVersions version = cookRecipeVersionsMapper.selectById(recipe.getCurrentVersionId());
                    if (version != null) {
                        vo.setRecipeName(version.getTitle());
                        vo.setRecipeCoverMediaId(version.getCoverMediaId());
                        // 查询作者昵称
                        if (version.getAuthorId() != null) {
                            CookUsers author = cookUsersMapper.selectById(version.getAuthorId());
                            if (author != null) {
                                vo.setRecipeAuthor(author.getNickname());
                            }
                        }
                    }
                }
            } catch (Exception e) {
                log.error("填充菜谱信息失败: recipeId={}", post.getRelatedRecipeId(), e);
            }
        }

        return vo;
    }
}
