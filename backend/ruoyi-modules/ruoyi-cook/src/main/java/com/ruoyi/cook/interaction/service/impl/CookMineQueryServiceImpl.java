package com.ruoyi.cook.interaction.service.impl;

import com.alibaba.fastjson2.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.cook.common.security.CookSecurityHelper;
import com.ruoyi.cook.community.domain.CookPosts;
import com.ruoyi.cook.community.domain.vo.CookPostVO;
import com.ruoyi.cook.community.mapper.CookPostsMapper;
import com.ruoyi.cook.interaction.domain.CookContentInteractions;
import com.ruoyi.cook.interaction.domain.vo.CookMineItemVO;
import com.ruoyi.cook.interaction.domain.vo.CookMineListVO;
import com.ruoyi.cook.interaction.mapper.CookContentInteractionsMapper;
import com.ruoyi.cook.interaction.service.ICookMineService;
import com.ruoyi.cook.operation.domain.MediaAsset;
import com.ruoyi.cook.operation.mapper.OperationMapper;
import com.ruoyi.cook.recipe.domain.CookRecipeVersions;
import com.ruoyi.cook.recipe.domain.CookRecipes;
import com.ruoyi.cook.recipe.mapper.CookRecipesMapper;
import com.ruoyi.cook.recipe.mapper.CookRecipeVersionsMapper;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;

@Service
public class CookMineQueryServiceImpl implements ICookMineService {

    @Autowired
    private CookContentInteractionsMapper cookContentInteractionsMapper;
    @Autowired
    private CookRecipesMapper cookRecipesMapper;
    @Autowired
    private CookRecipeVersionsMapper cookRecipeVersionsMapper;
    @Autowired
    private CookPostsMapper cookPostsMapper;
    @Autowired
    private CookUsersMapper cookUsersMapper;
    @Autowired
    private OperationMapper operationMapper;

    @Override
    public CookMineListVO listLiked(String type) {
        return listInteractions("like", type);
    }

    @Override
    public CookMineListVO listFavorited(String type) {
        return listInteractions("favorite", type);
    }

    private CookMineListVO listInteractions(String actionType, String type) {
        String normalizedType = normalizeType(type);
        Long userId = requireUserId();
        CookMineListVO response = buildCountSummary(actionType, userId);
        List<CookContentInteractions> interactions = cookContentInteractionsMapper.selectList(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, normalizedType)
                        .eq(CookContentInteractions::getActionType, actionType)
                        .eq(CookContentInteractions::getStatus, "active")
                        .orderByDesc(CookContentInteractions::getCreatedAt));
        List<?> list;
        if (interactions.isEmpty()) {
            list = List.of();
        } else {
            list = "recipe".equals(normalizedType)
                    ? buildRecipeList(interactions, userId, actionType)
                    : buildPostList(interactions, userId, actionType);
        }
        response.setList(list);
        return response;
    }

    private CookMineListVO buildCountSummary(String actionType, Long userId) {
        Long recipeCount = cookContentInteractionsMapper.selectCount(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, "recipe")
                        .eq(CookContentInteractions::getActionType, actionType)
                        .eq(CookContentInteractions::getStatus, "active"));
        Long postCount = cookContentInteractionsMapper.selectCount(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, "post")
                        .eq(CookContentInteractions::getActionType, actionType)
                        .eq(CookContentInteractions::getStatus, "active"));
        CookMineListVO vo = new CookMineListVO();
        vo.setRecipeCount(recipeCount == null ? 0L : recipeCount);
        vo.setPostCount(postCount == null ? 0L : postCount);
        vo.setTotalCount(vo.getRecipeCount() + vo.getPostCount());
        return vo;
    }

    private List<CookMineItemVO> buildRecipeList(List<CookContentInteractions> interactions, Long userId, String actionType) {
        Set<Long> recipeIds = interactions.stream()
                .map(CookContentInteractions::getTargetId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (recipeIds.isEmpty()) {
            return List.of();
        }
        Map<Long, CookRecipes> recipeMap = cookRecipesMapper.selectBatchIds(recipeIds).stream()
                .collect(Collectors.toMap(CookRecipes::getId, r -> r, (a, b) -> a, LinkedHashMap::new));
        Map<Long, CookRecipeVersions> versionMap = loadRecipeVersionMap(recipeIds);
        Set<Long> authorIds = recipeMap.values().stream()
                .map(CookRecipes::getAuthorId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, CookUsers> authorInfoMap = loadAuthorInfoMap(authorIds);
        Set<Long> oppositeTargetIds = queryOppositeTargetIds(userId, getOppositeAction(actionType), "recipe", recipeIds);

        List<CookMineItemVO> result = new ArrayList<>();
        for (CookContentInteractions interaction : interactions) {
            CookRecipes recipe = recipeMap.get(interaction.getTargetId());
            if (recipe == null) {
                continue;
            }
            CookRecipeVersions version = versionMap.get(interaction.getTargetId());
            CookUsers author = authorInfoMap.get(recipe.getAuthorId());

            CookMineItemVO vo = new CookMineItemVO();
            vo.setType("recipe");
            vo.setTypeId(interaction.getTargetId());
            vo.setInteractionTime(interaction.getCreatedAt());
            vo.setAuthorId(recipe.getAuthorId());
            vo.setAuthorName(author != null ? author.getNickname() : null);
            vo.setAuthorAvatar(author != null ? author.getAvatarUrl() : null);
            vo.setIsLiked("like".equals(actionType) || oppositeTargetIds.contains(interaction.getTargetId()));
            vo.setIsFavorited("favorite".equals(actionType) || oppositeTargetIds.contains(interaction.getTargetId()));
            if (version != null) {
                vo.setTypeName(version.getTitle());
                vo.setTypeIntro(version.getIntro());
                vo.setTypeAvatar(resolveCoverUrl(version.getCoverMediaId()));
            }
            result.add(vo);
        }
        return result;
    }

    private List<CookPostVO> buildPostList(List<CookContentInteractions> interactions, Long userId, String actionType) {
        Set<Long> postIds = interactions.stream()
                .map(CookContentInteractions::getTargetId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (postIds.isEmpty()) {
            return List.of();
        }
        Map<Long, CookPosts> postMap = cookPostsMapper.selectBatchIds(postIds).stream()
                .collect(Collectors.toMap(CookPosts::getId, p -> p, (a, b) -> a, LinkedHashMap::new));
        Set<Long> authorIds = postMap.values().stream()
                .map(CookPosts::getUserId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, CookUsers> authorInfoMap = loadAuthorInfoMap(authorIds);
        List<CookPosts> postList = new ArrayList<>(postMap.values());
        Map<Long, CookRecipeVersions> versionMap = loadPostRecipeVersionMap(postList);

        // 加载所有关联媒体（帖子图片 + 关联菜谱封面）
        Set<Long> allMediaIds = new HashSet<>();
        for (CookPosts post : postList) {
            if (StringUtils.isNotBlank(post.getMediaIdsJson())) {
                List<Long> ids = JSON.parseArray(post.getMediaIdsJson(), Long.class);
                if (ids != null) allMediaIds.addAll(ids);
            }
        }
        for (CookRecipeVersions version : versionMap.values()) {
            if (version.getCoverMediaId() != null) allMediaIds.add(version.getCoverMediaId());
        }
        Map<Long, MediaAsset> mediaMap = allMediaIds.isEmpty() ? Map.of()
                : operationMapper.selectMediaByIds(List.copyOf(allMediaIds)).stream()
                        .collect(Collectors.toMap(MediaAsset::getId, m -> m, (a, b) -> a, LinkedHashMap::new));

        Set<Long> oppositeTargetIds = queryOppositeTargetIds(userId, getOppositeAction(actionType), "post", postIds);
        Set<Long> followedIds = queryFollowedIds(userId, authorIds);

        List<CookPostVO> result = new ArrayList<>();
        for (CookContentInteractions interaction : interactions) {
            CookPosts post = postMap.get(interaction.getTargetId());
            if (post == null) {
                continue;
            }
            CookUsers author = authorInfoMap.get(post.getUserId());

            CookPostVO vo = new CookPostVO();
            vo.setId(post.getId());
            vo.setUserId(post.getUserId());
            vo.setUserNickname(author != null ? author.getNickname() : null);
            vo.setUserAvatar(author != null ? author.getAvatarUrl() : null);
            vo.setContent(post.getContent());
            vo.setMediaIdsJson(post.getMediaIdsJson());
            vo.setLikeCount(post.getLikeCount());
            vo.setFavoriteCount(post.getFavoriteCount());
            vo.setCommentCount(post.getCommentCount());
            vo.setIsLiked("like".equals(actionType) || oppositeTargetIds.contains(post.getId()));
            vo.setIsFavorited("favorite".equals(actionType) || oppositeTargetIds.contains(post.getId()));
            vo.setIsFollowed(followedIds.contains(post.getUserId()));
            vo.setTimeText(formatTimeAgo(post.getCreatedAt()));

            if (post.getRelatedRecipeId() != null) {
                CookRecipeVersions version = versionMap.get(post.getRelatedRecipeId());
                if (version != null) {
                    vo.setRecipeTitle(version.getTitle());
                    if (version.getCoverMediaId() != null) {
                        MediaAsset cover = mediaMap.get(version.getCoverMediaId());
                        if (cover != null) vo.setRecipeCover(cover.getUrl());
                    }
                }
            }

            result.add(vo);
        }
        return result;
    }

    private Map<Long, CookRecipeVersions> loadRecipeVersionMap(Set<Long> recipeIds) {
        if (recipeIds.isEmpty()) {
            return Map.of();
        }
        List<CookRecipeVersions> versions = cookRecipeVersionsMapper.selectList(
                new LambdaQueryWrapper<CookRecipeVersions>()
                        .select(CookRecipeVersions::getRecipeId, CookRecipeVersions::getTitle,
                                CookRecipeVersions::getIntro, CookRecipeVersions::getCoverMediaId,
                                CookRecipeVersions::getVersionNo)
                        .in(CookRecipeVersions::getRecipeId, recipeIds)
                        .orderByDesc(CookRecipeVersions::getVersionNo));
        return versions.stream().collect(Collectors.toMap(
                CookRecipeVersions::getRecipeId,
                v -> v,
                (a, b) -> a,
                LinkedHashMap::new));
    }

    private Map<Long, CookRecipeVersions> loadPostRecipeVersionMap(List<CookPosts> posts) {
        Set<Long> recipeIds = posts.stream()
                .map(CookPosts::getRelatedRecipeId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        if (recipeIds.isEmpty()) {
            return Map.of();
        }
        return loadRecipeVersionMap(recipeIds);
    }

    private Map<Long, CookUsers> loadAuthorInfoMap(Set<Long> userIds) {
        if (userIds.isEmpty()) {
            return Map.of();
        }
        return cookUsersMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(CookUsers::getId, u -> u, (a, b) -> a, LinkedHashMap::new));
    }

    private String resolveCoverUrl(Long mediaId) {
        if (mediaId == null) {
            return null;
        }
        MediaAsset media = operationMapper.selectMediaById(mediaId);
        return media == null ? null : media.getUrl();
    }

    private String normalizeType(String type) {
        if ("recipe".equalsIgnoreCase(type)) {
            return "recipe";
        }
        if ("post".equalsIgnoreCase(type)) {
            return "post";
        }
        throw new ServiceException("type only supports recipe or post");
    }

    private Long requireUserId() {
        return CookSecurityHelper.requireUserId();
    }

    private String getOppositeAction(String actionType) {
        return "like".equals(actionType) ? "favorite" : "like";
    }

    private Set<Long> queryOppositeTargetIds(Long userId, String oppositeAction, String targetType, Set<Long> targetIds) {
        if (targetIds.isEmpty()) {
            return Collections.emptySet();
        }
        List<CookContentInteractions> oppositeInteractions = cookContentInteractionsMapper.selectList(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, targetType)
                        .eq(CookContentInteractions::getActionType, oppositeAction)
                        .eq(CookContentInteractions::getStatus, "active")
                        .in(CookContentInteractions::getTargetId, targetIds));
        return oppositeInteractions.stream()
                .map(CookContentInteractions::getTargetId)
                .collect(Collectors.toSet());
    }

    private Set<Long> queryFollowedIds(Long userId, Set<Long> authorIds) {
        if (authorIds.isEmpty()) {
            return Collections.emptySet();
        }
        List<CookContentInteractions> follows = cookContentInteractionsMapper.selectList(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getActionType, "follow")
                        .eq(CookContentInteractions::getStatus, "active")
                        .in(CookContentInteractions::getTargetId, authorIds));
        return follows.stream()
                .map(CookContentInteractions::getTargetId)
                .collect(Collectors.toSet());
    }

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
}
