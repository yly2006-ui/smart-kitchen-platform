package com.ruoyi.cook.search.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.cook.interaction.domain.CookContentInteractions;
import com.ruoyi.cook.interaction.mapper.CookContentInteractionsMapper;
import com.ruoyi.cook.operation.domain.MediaAsset;
import com.ruoyi.cook.operation.mapper.OperationMapper;
import com.ruoyi.cook.recipe.domain.CookCategories;
import com.ruoyi.cook.recipe.domain.CookRecipeVersions;
import com.ruoyi.cook.recipe.domain.CookRecipes;
import com.ruoyi.cook.recipe.mapper.CookCategoriesMapper;
import com.ruoyi.cook.recipe.mapper.CookRecipeVersionsMapper;
import com.ruoyi.cook.recipe.mapper.CookRecipesMapper;
import com.ruoyi.cook.search.domain.vo.CookSearchRecipeVO;
import com.ruoyi.cook.search.domain.vo.CookSearchUserVO;
import com.ruoyi.cook.search.domain.vo.CookSearchVO;
import com.ruoyi.cook.search.service.ICookSearchService;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 搜索服务实现。
 */
@Service
public class CookSearchServiceImpl implements ICookSearchService
{
    private static final String SEARCH_HISTORY_KEY_PREFIX = "cook:search:history:";
    private static final String SEARCH_HOT_KEY = "cook:search:hot";

    @Autowired
    private CookRecipesMapper cookRecipesMapper;

    @Autowired
    private CookRecipeVersionsMapper cookRecipeVersionsMapper;

    @Autowired
    private OperationMapper operationMapper;

    @Autowired
    private CookUsersMapper cookUsersMapper;

    @Autowired
    private CookContentInteractionsMapper cookContentInteractionsMapper;

    @Autowired
    private CookCategoriesMapper cookCategoriesMapper;

    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public CookSearchVO search(String keyword, Integer pageNum, Integer pageSize)
    {
        int safePageNum = pageNum == null || pageNum < 1 ? 1 : pageNum;
        int safePageSize = pageSize == null || pageSize < 1 ? 20 : pageSize;
        String safeKeyword = keyword == null ? null : keyword.trim();

        // 不传 keyword 返回 5 条推荐菜谱 + 5 个推荐用户
        if (!StringUtils.hasText(safeKeyword))
        {
            IPage<CookSearchRecipeVO> recipePage = searchRecipePage(null, null, safePageNum, safePageSize);
            IPage<CookSearchUserVO> userPage = searchUserPage(null, safePageNum, safePageSize);
            return new CookSearchVO(recipePage, userPage);
        }

        // textKeyword 始终传原文；额外匹配分类名则附加 categoryCode
        String categoryCode = null;
        CookCategories cat = cookCategoriesMapper.selectOne(
                new LambdaQueryWrapper<CookCategories>()
                        .eq(CookCategories::getName, safeKeyword)
                        .isNull(CookCategories::getDeletedAt));
        if (cat != null)
        {
            categoryCode = cat.getCategoryCode();
        }

        IPage<CookSearchRecipeVO> recipePage = searchRecipePage(safeKeyword, categoryCode, safePageNum, safePageSize);
        IPage<CookSearchUserVO> userPage = searchUserPage(safeKeyword, safePageNum, 10);

        rememberSearchKeyword(safeKeyword);

        return new CookSearchVO(recipePage, userPage);
    }

    /**
     * 菜谱搜索。
     */
    private IPage<CookSearchRecipeVO> searchRecipePage(String keyword, String categoryCode, int pageNum, int pageSize)
    {
        Set<Long> matchedRecipeIds = null;
        boolean textMatchedAny = true;
        if (StringUtils.hasText(keyword))
        {
            List<CookRecipeVersions> matchedVersions = cookRecipeVersionsMapper.selectList(
                    new LambdaQueryWrapper<CookRecipeVersions>()
                            .isNull(CookRecipeVersions::getDeletedAt)
                            .and(wrapper -> wrapper.like(CookRecipeVersions::getTitle, keyword)
                                    .or()
                                    .like(CookRecipeVersions::getIngredientsJson, keyword)));
            matchedRecipeIds = matchedVersions.stream()
                    .map(CookRecipeVersions::getRecipeId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toSet());
            textMatchedAny = !matchedRecipeIds.isEmpty();
        }

        final Set<Long> finalMatchedIds = matchedRecipeIds;

        Page<CookRecipes> recipePage = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CookRecipes> recipeWrapper = new LambdaQueryWrapper<CookRecipes>()
                .isNull(CookRecipes::getDeletedAt)
                .eq(CookRecipes::getPublishStatus, "online")
                .eq(CookRecipes::getReviewStatus, "published")
                .orderByDesc(CookRecipes::getLikeCount);

        boolean hasTextFilter = finalMatchedIds != null && textMatchedAny;
        boolean hasCategoryFilter = StringUtils.hasText(categoryCode);

        // keyword 有值但文本和分类都没命中 → 无结果
        if (StringUtils.hasText(keyword) && !hasTextFilter && !hasCategoryFilter)
        {
            return new Page<>(pageNum, pageSize, 0);
        }

        if (hasTextFilter && hasCategoryFilter)
        {
            recipeWrapper.and(w -> w.in(CookRecipes::getId, finalMatchedIds)
                    .or()
                    .eq(CookRecipes::getCategoryCode, categoryCode));
        }
        else if (hasTextFilter)
        {
            recipeWrapper.in(CookRecipes::getId, finalMatchedIds);
        }
        else if (hasCategoryFilter)
        {
            recipeWrapper.eq(CookRecipes::getCategoryCode, categoryCode);
        }

        cookRecipesMapper.selectPage(recipePage, recipeWrapper);

        List<Long> recipeIds = recipePage.getRecords().stream().map(CookRecipes::getId).toList();
        if (recipeIds.isEmpty())
        {
            Page<CookSearchRecipeVO> empty = new Page<>(pageNum, pageSize, recipePage.getTotal());
            empty.setRecords(List.of());
            return empty;
        }

        List<CookRecipeVersions> versions = cookRecipeVersionsMapper.selectList(
                new LambdaQueryWrapper<CookRecipeVersions>()
                        .select(CookRecipeVersions::getRecipeId, CookRecipeVersions::getId,
                                CookRecipeVersions::getTitle, CookRecipeVersions::getCoverMediaId,
                                CookRecipeVersions::getDifficulty, CookRecipeVersions::getCookTime,
                                CookRecipeVersions::getIntro, CookRecipeVersions::getDeletedAt)
                        .in(CookRecipeVersions::getRecipeId, recipeIds)
                        .isNull(CookRecipeVersions::getDeletedAt)
                        .orderByDesc(CookRecipeVersions::getVersionNo));
        Map<Long, CookRecipeVersions> latestVersionMap = new LinkedHashMap<>();
        for (CookRecipeVersions version : versions)
        {
            if (version.getRecipeId() != null && !latestVersionMap.containsKey(version.getRecipeId()))
            {
                latestVersionMap.put(version.getRecipeId(), version);
            }
        }

        Map<Long, String> mediaUrlMap = loadMediaUrlMap(versions.stream()
                .map(CookRecipeVersions::getCoverMediaId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet()));

        List<CookSearchRecipeVO> voList = new ArrayList<>();
        for (CookRecipes recipe : recipePage.getRecords())
        {
            CookRecipeVersions version = latestVersionMap.get(recipe.getId());
            if (version == null)
            {
                continue;
            }
            CookSearchRecipeVO vo = new CookSearchRecipeVO();
            vo.setId(recipe.getId());
            vo.setTitle(version.getTitle());
            vo.setIntro(version.getIntro());
            vo.setDifficulty(version.getDifficulty());
            vo.setCookTime(version.getCookTime());
            vo.setLikeCount(recipe.getLikeCount());
            vo.setCoverUrl(version.getCoverMediaId() == null ? null : mediaUrlMap.get(version.getCoverMediaId()));
            voList.add(vo);
        }

        Page<CookSearchRecipeVO> result = new Page<>(pageNum, pageSize, recipePage.getTotal());

        // 标记当前用户是否已点赞
        Long currentUserId = SecurityUtils.getUserId();
        if (currentUserId != null && !voList.isEmpty()) {
            List<Long> ids = voList.stream().map(CookSearchRecipeVO::getId).toList();
            List<CookContentInteractions> likes = cookContentInteractionsMapper.selectList(
                    new LambdaQueryWrapper<CookContentInteractions>()
                            .eq(CookContentInteractions::getUserId, currentUserId)
                            .eq(CookContentInteractions::getTargetType, "recipe")
                            .eq(CookContentInteractions::getActionType, "like")
                            .eq(CookContentInteractions::getStatus, "active")
                            .in(CookContentInteractions::getTargetId, ids));
            Set<Long> likedIds = likes.stream()
                    .map(CookContentInteractions::getTargetId)
                    .collect(Collectors.toSet());
            for (CookSearchRecipeVO vo : voList) {
                vo.setIsLiked(likedIds.contains(vo.getId()));
            }
        }

        result.setRecords(voList);
        return result;
    }

    /**
     * 用户搜索。
     */
    private IPage<CookSearchUserVO> searchUserPage(String keyword, int pageNum, int pageSize)
    {
        Page<CookUsers> userPage = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CookUsers> userWrapper = new LambdaQueryWrapper<CookUsers>()
                .isNull(CookUsers::getDeletedAt)
                .eq(CookUsers::getStatus, "normal")
                .orderByDesc(CookUsers::getId);
        if (StringUtils.hasText(keyword))
        {
            userWrapper.like(CookUsers::getNickname, keyword);
        }
        cookUsersMapper.selectPage(userPage, userWrapper);

        List<CookSearchUserVO> voList = userPage.getRecords().stream().map(user -> {
            CookSearchUserVO vo = new CookSearchUserVO();
            vo.setId(user.getId());
            vo.setNickname(user.getNickname());
            vo.setBio(user.getBio());
            vo.setAvatarUrl(user.getAvatarUrl());
            return vo;
        }).toList();

        // 批量查粉丝数和当前登录用户关注状态
        if (!voList.isEmpty())
        {
            List<Long> userIds = voList.stream().map(CookSearchUserVO::getId).toList();
            List<Map<String, Object>> counts = cookContentInteractionsMapper.selectMaps(
                    new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<CookContentInteractions>()
                            .select("target_id, COUNT(*) as cnt")
                            .eq("target_type", "user")
                            .eq("action_type", "follow")
                            .eq("status", "active")
                            .in("target_id", userIds)
                            .groupBy("target_id"));
            Map<Long, Long> followerMap = counts.stream()
                    .collect(Collectors.toMap(
                            m -> (Long) m.get("target_id"),
                            m -> ((Number) m.get("cnt")).longValue()));
            for (CookSearchUserVO vo : voList)
            {
                vo.setFollowerCount(followerMap.getOrDefault(vo.getId(), 0L));
            }

            // 批量查当前登录用户是否已关注
            Long currentUserId = SecurityUtils.getUserId();
            if (currentUserId != null)
            {
                List<CookContentInteractions> follows = cookContentInteractionsMapper.selectList(
                        new LambdaQueryWrapper<CookContentInteractions>()
                                .eq(CookContentInteractions::getUserId, currentUserId)
                                .eq(CookContentInteractions::getTargetType, "user")
                                .eq(CookContentInteractions::getActionType, "follow")
                                .eq(CookContentInteractions::getStatus, "active")
                                .in(CookContentInteractions::getTargetId, userIds));
                Set<Long> followedIds = follows.stream()
                        .map(CookContentInteractions::getTargetId)
                        .collect(Collectors.toSet());
                for (CookSearchUserVO vo : voList)
                {
                    vo.setIsFollowed(followedIds.contains(vo.getId()));
                }
            }
        }

        Page<CookSearchUserVO> result = new Page<>(pageNum, pageSize, userPage.getTotal());
        result.setRecords(voList);
        return result;
    }

    /**
     * 批量加载媒体 URL。
     */
    private Map<Long, String> loadMediaUrlMap(Set<Long> mediaIds)
    {
        if (mediaIds == null || mediaIds.isEmpty())
        {
            return Map.of();
        }
        return operationMapper.selectMediaByIds(List.copyOf(mediaIds)).stream()
                .collect(Collectors.toMap(MediaAsset::getId, MediaAsset::getUrl, (a, b) -> a));
    }

    private void rememberSearchKeyword(String keyword)
    {
        stringRedisTemplate.opsForZSet().incrementScore(SEARCH_HOT_KEY, keyword, 1D);
        Long userId = SecurityUtils.getUserId();
        if (userId == null)
        {
            return;
        }
        String key = SEARCH_HISTORY_KEY_PREFIX + userId;
        stringRedisTemplate.opsForList().remove(key, 0, keyword);
        stringRedisTemplate.opsForList().leftPush(key, keyword);
        stringRedisTemplate.opsForList().trim(key, 0, 9);
        stringRedisTemplate.expire(key, 180, TimeUnit.DAYS);
    }
}
