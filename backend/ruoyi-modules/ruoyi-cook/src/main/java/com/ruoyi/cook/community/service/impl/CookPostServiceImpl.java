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
import com.ruoyi.cook.community.domain.vo.CookPostVO;
import com.ruoyi.cook.community.domain.vo.HotTopicVO;
import com.ruoyi.cook.community.mapper.CookPostsMapper;
import com.ruoyi.cook.community.service.ICookPostService;
import com.ruoyi.cook.interaction.domain.CookContentInteractions;
import com.ruoyi.cook.interaction.mapper.CookContentInteractionsMapper;
import com.ruoyi.cook.operation.domain.MediaAsset;
import com.ruoyi.cook.operation.mapper.OperationMapper;
import com.ruoyi.cook.recipe.domain.CookRecipes;
import com.ruoyi.cook.recipe.domain.CookRecipeVersions;
import com.ruoyi.cook.recipe.mapper.CookRecipesMapper;
import com.ruoyi.cook.recipe.mapper.CookRecipeVersionsMapper;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import com.ruoyi.cook.community.dto.CreatePostRequest;
import com.ruoyi.cook.community.dto.SharePostRequest;
import com.ruoyi.cook.message.service.IChatService;
import com.ruoyi.cook.message.websocket.ChatWebSocketHandler;
import com.ruoyi.cook.message.vo.ChatConversationVo;
import com.ruoyi.cook.message.vo.ChatMessageVo;
import com.ruoyi.cook.message.vo.GroupChatMessageVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.alibaba.fastjson.JSON;

/**
 * 社区动态（帖子）Service 实现
 * 支持分页查询（全部/关注/按分类），自动装配关联菜谱封面和用户信息
 */
@Service
public class CookPostServiceImpl extends ServiceImpl<CookPostsMapper, CookPosts> implements ICookPostService {

    @Autowired
    private CookUsersMapper cookUsersMapper;

    @Autowired
    private CookRecipeVersionsMapper cookRecipeVersionsMapper;

    @Autowired
    private OperationMapper operationMapper;

    @Autowired
    private CookContentInteractionsMapper cookContentInteractionsMapper;

    @Autowired
    private CookRecipesMapper cookRecipesMapper;

    @Autowired
    @Lazy
    private IChatService chatService;

    @Autowired
    @Lazy
    private ChatWebSocketHandler chatWebSocketHandler;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    /**
     * 分页查询动态
     * type=null → 推荐（按时间倒序）；
     * type=follow → 查询当前用户关注用户的动态；
     * type=话题名称 → 按话题过滤。
     * 查出后装配关联菜谱封面、用户昵称/头像等信息。
     */
    public IPage<CookPostVO> pagePosts(String type, Integer pageNum, Integer pageSize) {
        Page<CookPosts> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CookPosts> wrapper = new LambdaQueryWrapper<CookPosts>()
                .isNull(CookPosts::getDeletedAt)
                .eq(CookPosts::getStatus, "published");

        // 按时间倒序（最新在前）
        wrapper.orderByDesc(CookPosts::getCreatedAt);

        if ("follow".equals(type)) {
            // 关注模式：查当前用户的关注列表，筛选这些用户的动态
            Long userId = requireUserId();
            List<CookContentInteractions> follows = cookContentInteractionsMapper.selectList(
                    new LambdaQueryWrapper<CookContentInteractions>()
                            .eq(CookContentInteractions::getUserId, userId)
                            .eq(CookContentInteractions::getTargetType, "user")
                            .eq(CookContentInteractions::getActionType, "follow")
                            .eq(CookContentInteractions::getStatus, "active"));
            if (follows.isEmpty()) return new Page<>(pageNum, pageSize, 0);
            Set<Long> followedIds = follows.stream()
                    .map(CookContentInteractions::getTargetId)
                    .collect(Collectors.toSet());
            wrapper.in(CookPosts::getUserId, followedIds);
        } else if ("checkin".equals(type)) {
            wrapper.eq(CookPosts::getSourceType, "checkin").orderByDesc(CookPosts::getLikeCount);
        } else if (type != null && !type.isEmpty()) {
            // 话题过滤模式：按话题名称筛选动态
            wrapper.apply("JSON_CONTAINS(topics_json, CONCAT('\"', {0}, '\"'))", type);
        }

        baseMapper.selectPage(page, wrapper);

        List<CookPosts> records = page.getRecords();
        if (records.isEmpty()) {
            return new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        }

        // 批量查询用户信息，按用户ID索引
        Set<Long> userIds = records.stream().map(CookPosts::getUserId).collect(Collectors.toSet());
        Map<Long, CookUsers> userMap = cookUsersMapper.selectBatchIds(userIds)
                .stream().collect(Collectors.toMap(CookUsers::getId, u -> u));

        // 批量查询关联菜谱的最新版本及封面媒体资源
        Set<Long> recipeIds = records.stream()
                .map(CookPosts::getRelatedRecipeId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Map<Long, CookRecipeVersions> versionMap = Map.of();
        Map<Long, MediaAsset> mediaMap = Map.of();
        if (!recipeIds.isEmpty()) {
            // 按关联菜谱ID批量取版本信息，用于回填帖子里的菜谱标题和封面。
            List<CookRecipeVersions> versions = cookRecipeVersionsMapper.selectList(
                    new LambdaQueryWrapper<CookRecipeVersions>()
                            .select(CookRecipeVersions::getRecipeId, CookRecipeVersions::getTitle, CookRecipeVersions::getCoverMediaId)
                            .in(CookRecipeVersions::getRecipeId, recipeIds)
                            .orderByDesc(CookRecipeVersions::getVersionNo));
            versionMap = versions.stream().collect(Collectors.toMap(
                    CookRecipeVersions::getRecipeId,
                    v -> v,
                    (first, ignored) -> first));
            Set<Long> mediaIds = versions.stream()
                    .map(CookRecipeVersions::getCoverMediaId)
                    .filter(id -> id != null)
                    .collect(Collectors.toSet());
            if (!mediaIds.isEmpty()) {
                mediaMap = operationMapper.selectMediaByIds(List.copyOf(mediaIds))
                        .stream().collect(Collectors.toMap(MediaAsset::getId, m -> m));
            }
        }

        // 批量查询动态配图媒体资源（mediaIdsJson → 实际 URL）
        Set<Long> postMediaIds = records.stream()
                .map(p -> parseMediaIds(p.getMediaIdsJson()))
                .flatMap(List::stream)
                .collect(Collectors.toSet());
        if (!postMediaIds.isEmpty()) {
            Map<Long, MediaAsset> postMediaMap = operationMapper.selectMediaByIds(List.copyOf(postMediaIds))
                    .stream().collect(Collectors.toMap(MediaAsset::getId, m -> m));
            // 合并到 mediaMap
            if (mediaMap.isEmpty()) {
                mediaMap = postMediaMap;
            } else {
                mediaMap = new java.util.HashMap<>(mediaMap);
                mediaMap.putAll(postMediaMap);
            }
        }

        final Map<Long, CookRecipeVersions> finalVersionMap = versionMap;
        final Map<Long, MediaAsset> finalMediaMap = mediaMap;
        IPage<CookPostVO> voPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        List<CookPostVO> voList = records.stream()
                .map(p -> toVO(p, userMap, finalVersionMap, finalMediaMap))
                .collect(Collectors.toList());

        // 标记当前用户是否已点赞/收藏
        Long currentUserId = SecurityUtils.getUserId();
        if (currentUserId != null && !voList.isEmpty()) {
            List<Long> postIds = voList.stream().map(CookPostVO::getId).toList();
            List<CookContentInteractions> interactions = cookContentInteractionsMapper.selectList(
                    new LambdaQueryWrapper<CookContentInteractions>()
                            .eq(CookContentInteractions::getUserId, currentUserId)
                            .eq(CookContentInteractions::getTargetType, "post")
                            .eq(CookContentInteractions::getStatus, "active")
                            .in(CookContentInteractions::getTargetId, postIds)
                            .in(CookContentInteractions::getActionType, "like", "favorite"));
            Set<Long> likedIds = interactions.stream()
                    .filter(i -> "like".equals(i.getActionType()))
                    .map(CookContentInteractions::getTargetId)
                    .collect(Collectors.toSet());
            Set<Long> favoritedIds = interactions.stream()
                    .filter(i -> "favorite".equals(i.getActionType()))
                    .map(CookContentInteractions::getTargetId)
                    .collect(Collectors.toSet());
            for (CookPostVO vo : voList) {
                vo.setIsLiked(likedIds.contains(vo.getId()));
                vo.setIsFavorited(favoritedIds.contains(vo.getId()));
            }

            // 标记当前用户是否已关注作者
            Set<Long> authorIds = voList.stream().map(CookPostVO::getUserId).collect(Collectors.toSet());
            List<CookContentInteractions> follows = cookContentInteractionsMapper.selectList(
                    new LambdaQueryWrapper<CookContentInteractions>()
                            .eq(CookContentInteractions::getUserId, currentUserId)
                            .eq(CookContentInteractions::getTargetType, "user")
                            .eq(CookContentInteractions::getActionType, "follow")
                            .eq(CookContentInteractions::getStatus, "active")
                            .in(CookContentInteractions::getTargetId, authorIds));
            Set<Long> followedIds = follows.stream()
                    .map(CookContentInteractions::getTargetId)
                    .collect(Collectors.toSet());
            for (CookPostVO vo : voList) {
                vo.setIsFollowed(followedIds.contains(vo.getUserId()));
            }
        }

        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public CookPostVO getPostDetail(Long id) {
        CookPosts post = baseMapper.selectOne(
                new LambdaQueryWrapper<CookPosts>()
                        .eq(CookPosts::getId, id)
                        .isNull(CookPosts::getDeletedAt));
        if (post == null) {
            throw new ServiceException("帖子不存在");
        }

        // 用户
        CookUsers user = cookUsersMapper.selectById(post.getUserId());
        Map<Long, CookUsers> userMap = user != null
                ? Map.of(user.getId(), user) : Map.of();

        // 关联菜谱封面
        Map<Long, CookRecipeVersions> versionMap = Map.of();
        Map<Long, MediaAsset> mediaMap = Map.of();
        if (post.getRelatedRecipeId() != null) {
            CookRecipeVersions version = cookRecipeVersionsMapper.selectOne(
                    new LambdaQueryWrapper<CookRecipeVersions>()
                            .select(CookRecipeVersions::getRecipeId, CookRecipeVersions::getTitle, CookRecipeVersions::getCoverMediaId)
                            .eq(CookRecipeVersions::getRecipeId, post.getRelatedRecipeId())
                            .orderByDesc(CookRecipeVersions::getVersionNo)
                            .last("LIMIT 1"));
            if (version != null) {
                versionMap = Map.of(version.getRecipeId(), version);
                if (version.getCoverMediaId() != null) {
                    MediaAsset media = operationMapper.selectMediaById(version.getCoverMediaId());
                    if (media != null) {
                        mediaMap = Map.of(media.getId(), media);
                    }
                }
            }
        }

        // 动态配图
        List<Long> postMediaIds = parseMediaIds(post.getMediaIdsJson());
        if (!postMediaIds.isEmpty()) {
            List<MediaAsset> postMediaList = operationMapper.selectMediaByIds(postMediaIds);
            Map<Long, MediaAsset> postMediaMap = postMediaList.stream()
                    .collect(Collectors.toMap(MediaAsset::getId, m -> m));
            if (mediaMap.isEmpty()) {
                mediaMap = postMediaMap;
            } else {
                Map<Long, MediaAsset> merged = new java.util.HashMap<>(mediaMap);
                merged.putAll(postMediaMap);
                mediaMap = merged;
            }
        }

        CookPostVO vo = toVO(post, userMap, versionMap, mediaMap);

        // 当前用户交互状态
        Long currentUserId = SecurityUtils.getUserId();
        if (currentUserId != null) {
            List<CookContentInteractions> interactions = cookContentInteractionsMapper.selectList(
                    new LambdaQueryWrapper<CookContentInteractions>()
                            .eq(CookContentInteractions::getUserId, currentUserId)
                            .eq(CookContentInteractions::getTargetId, id)
                            .eq(CookContentInteractions::getTargetType, "post")
                            .eq(CookContentInteractions::getStatus, "active")
                            .in(CookContentInteractions::getActionType, "like", "favorite"));
            vo.setIsLiked(interactions.stream().anyMatch(i -> "like".equals(i.getActionType())));
            vo.setIsFavorited(interactions.stream().anyMatch(i -> "favorite".equals(i.getActionType())));

            // 是否关注作者
            long count = cookContentInteractionsMapper.selectCount(
                    new LambdaQueryWrapper<CookContentInteractions>()
                            .eq(CookContentInteractions::getUserId, currentUserId)
                            .eq(CookContentInteractions::getTargetId, post.getUserId())
                            .eq(CookContentInteractions::getTargetType, "user")
                            .eq(CookContentInteractions::getActionType, "follow")
                            .eq(CookContentInteractions::getStatus, "active"));
            vo.setIsFollowed(count > 0);
        }

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sharePost(Long postId, SharePostRequest request) {
        Long userId = requireUserId();
        if (request == null || request.getTargetType() == null || request.getTargetId() == null) {
            throw new ServiceException("目标类型和目标ID不能为空");
        }

        // 验证动态存在
        CookPosts post = baseMapper.selectById(postId);
        if (post == null || post.getDeletedAt() != null || !"published".equals(post.getStatus())) {
            throw new ServiceException("动态不存在");
        }

        if ("user".equals(request.getTargetType())) {
            shareToUser(userId, postId, request.getTargetId(), request.getText());
        } else if ("group".equals(request.getTargetType())) {
            shareToGroup(userId, postId, request.getTargetId(), request.getText());
        } else {
            throw new ServiceException("不支持的目标类型，仅支持 user/group");
        }
    }

    /**
     * 分享动态给互关用户：创建/获取单聊会话 → 发送分享消息 → WebSocket 实时推送
     */
    private void shareToUser(Long userId, Long postId, Long targetUserId, String text) {
        if (userId.equals(targetUserId)) {
            throw new ServiceException("不能分享给自己");
        }
        // 校验互相关注
        boolean followed = cookContentInteractionsMapper.selectCount(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetId, targetUserId)
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getActionType, "follow")
                        .eq(CookContentInteractions::getStatus, "active")) > 0;
        boolean followedBack = cookContentInteractionsMapper.selectCount(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, targetUserId)
                        .eq(CookContentInteractions::getTargetId, userId)
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getActionType, "follow")
                        .eq(CookContentInteractions::getStatus, "active")) > 0;
        if (!followed || !followedBack) {
            throw new ServiceException("仅可分享给互相关注的用户");
        }

        // 创建/获取单聊会话
        ChatConversationVo conv = chatService.createSingleConversation(targetUserId);
        // 发送分享消息
        ChatMessageVo msg = chatService.sendShareMessage(userId, conv.getId(), postId, text);
        // WebSocket 推送
        try {
            chatWebSocketHandler.pushToUsers(
                    chatService.listConversationMemberUserIds(conv.getId()), "message", msg);
        } catch (Exception ignored) {}
    }

    /**
     * 分享动态给群聊：校验群成员身份 → 发送群分享消息 → WebSocket 实时推送给所有群成员
     */
    private void shareToGroup(Long userId, Long postId, Long groupId, String text) {
        // 校验群组存在 + 当前用户是群成员（listGroupMemberUserIds 内部校验）
        chatService.listGroupMemberUserIds(groupId);

        GroupChatMessageVo msg = chatService.sendGroupShareMessage(userId, groupId, postId, text);
        try {
            chatWebSocketHandler.pushToUsers(
                    chatService.listGroupMemberUserIds(groupId), "group_message", msg);
        } catch (Exception ignored) {}
    }

    private Long requireUserId() {
        return CookSecurityHelper.requireUserId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likePost(Long id) {
        toggleInteraction(id, "like", true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikePost(Long id) {
        toggleInteraction(id, "like", false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void favoritePost(Long id) {
        toggleInteraction(id, "favorite", true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfavoritePost(Long id) {
        toggleInteraction(id, "favorite", false);
    }

    @Override
    public List<HotTopicVO> listHotTopics(int limit) {
        // 查出所有已发布动态的 topic_codes_json
        List<CookPosts> posts = baseMapper.selectList(
                new LambdaQueryWrapper<CookPosts>()
                        .isNull(CookPosts::getDeletedAt)
                        .eq(CookPosts::getStatus, "published")
                        .isNotNull(CookPosts::getTopicsJson)
                        .ne(CookPosts::getTopicsJson, "")
                        .select(CookPosts::getTopicsJson));
        if (posts.isEmpty()) return List.of();

        // 解析 JSON 数组，统计每个话题出现次数
        Map<String, Long> countMap = new HashMap<>();
        for (CookPosts post : posts) {
            List<String> codes = parseTopics(post.getTopicsJson());
            for (String code : codes) {
                if (code != null && !code.isBlank()) {
                    countMap.merge(code, 1L, Long::sum);
                }
            }
        }

        return countMap.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .map(e -> new HotTopicVO(e.getKey(), e.getValue()))
                .toList();
    }

    /**
     * 解析 topicsJson JSON 数组为字符串列表。
     */
    private List<String> parseTopics(String topicsJson) {
        if (topicsJson == null || topicsJson.isBlank()) return List.of();
        try {
            return objectMapper.readValue(topicsJson, new TypeReference<List<String>>() {});
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * 实体转VO：填充用户昵称/头像、关联菜谱标题/封面URL
     */
    private CookPostVO toVO(CookPosts entity, Map<Long, CookUsers> userMap,
                            Map<Long, CookRecipeVersions> versionMap,
                            Map<Long, MediaAsset> mediaMap) {
        CookPostVO vo = new CookPostVO();
        vo.setId(entity.getId());
        vo.setUserId(entity.getUserId());
        vo.setContent(entity.getContent());
        vo.setMediaIdsJson(entity.getMediaIdsJson());
        // 解析配图 URL
        List<Long> postMediaIds = parseMediaIds(entity.getMediaIdsJson());
        if (!postMediaIds.isEmpty() && mediaMap != null) {
            List<String> urls = postMediaIds.stream()
                    .map(mediaMap::get)
                    .filter(Objects::nonNull)
                    .map(MediaAsset::getUrl)
                    .toList();
            vo.setMediaUrls(urls);
        } else {
            vo.setMediaUrls(List.of());
        }
        vo.setLikeCount(entity.getLikeCount());
        vo.setFavoriteCount(entity.getFavoriteCount());
        vo.setCommentCount(entity.getCommentCount());
        vo.setStatus(entity.getStatus());
        vo.setRejectReason(entity.getRejectReason());
        vo.setTimeText(formatTimeAgo(entity.getCreatedAt()));

        CookUsers user = userMap.get(entity.getUserId());
        if (user != null) {
            vo.setUserNickname(user.getNickname());
            vo.setUserAvatar(user.getAvatarUrl());
        }

        if (entity.getRelatedRecipeId() != null) {
            CookRecipeVersions version = versionMap.get(entity.getRelatedRecipeId());
            if (version != null) {
                vo.setRecipeTitle(version.getTitle());
                if (version.getCoverMediaId() != null) {
                    MediaAsset media = mediaMap.get(version.getCoverMediaId());
                    if (media != null) {
                        vo.setRecipeCover(media.getUrl());
                    }
                }
            }
        }

        return vo;
    }

    /**
     * 解析 mediaIdsJson JSON 数组为 Long 列表。
     */
    private List<Long> parseMediaIds(String mediaIdsJson) {
        if (mediaIdsJson == null || mediaIdsJson.isBlank()) {
            return List.of();
        }
        try {
            return objectMapper.readValue(mediaIdsJson, new TypeReference<List<Long>>() {});
        } catch (Exception e) {
            return List.of();
        }
    }

    /**
     * Date 转相对时间文案（刚刚/N分钟前/N小时前/N天前/N个月前/N年前）
     */
    private String formatTimeAgo(Date date) {
        if (date == null) return "";
        LocalDateTime then = date.toInstant().atZone(ZoneId.of("Asia/Shanghai")).toLocalDateTime();
        LocalDateTime now = LocalDateTime.now(ZoneId.of("Asia/Shanghai"));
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

    private void toggleInteraction(Long postId, String actionType, boolean active) {
        Long userId = requireUserId();

        CookPosts post = baseMapper.selectById(postId);
        if (post == null || post.getDeletedAt() != null) {
            throw new ServiceException("帖子不存在");
        }

        if (active) {
            try {
                CookContentInteractions record = new CookContentInteractions();
                record.setUserId(userId);
                record.setTargetId(postId);
                record.setTargetType("post");
                record.setActionType(actionType);
                record.setStatus("active");
                record.setCreatedAt(new Date());
                record.setUpdatedAt(new Date());
                cookContentInteractionsMapper.insert(record);
                incrementCount(postId, actionType, 1);
            } catch (DuplicateKeyException e) {
                // 已存在记录，从 inactive 恢复 active
                boolean reactivated = cookContentInteractionsMapper.update(null,
                        new LambdaUpdateWrapper<CookContentInteractions>()
                                .eq(CookContentInteractions::getUserId, userId)
                                .eq(CookContentInteractions::getTargetId, postId)
                                .eq(CookContentInteractions::getTargetType, "post")
                                .eq(CookContentInteractions::getActionType, actionType)
                                .eq(CookContentInteractions::getStatus, "inactive")
                                .set(CookContentInteractions::getStatus, "active")
                                .set(CookContentInteractions::getUpdatedAt, new Date())) > 0;
                if (reactivated) {
                    incrementCount(postId, actionType, 1);
                }
            }
            return;
        }

        int changed = cookContentInteractionsMapper.update(null,
                new LambdaUpdateWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetId, postId)
                        .eq(CookContentInteractions::getTargetType, "post")
                        .eq(CookContentInteractions::getActionType, actionType)
                        .eq(CookContentInteractions::getStatus, "active")
                        .set(CookContentInteractions::getStatus, "inactive")
                        .set(CookContentInteractions::getUpdatedAt, new Date()));
        if (changed > 0) {
            incrementCount(postId, actionType, -1);
        }
    }

    private void incrementCount(Long postId, String actionType, int delta) {
        if ("like".equals(actionType)) {
            baseMapper.update(null, new LambdaUpdateWrapper<CookPosts>()
                    .eq(CookPosts::getId, postId)
                    .setSql("like_count = GREATEST(COALESCE(like_count, 0) + " + delta + ", 0)"));
        } else if ("favorite".equals(actionType)) {
            baseMapper.update(null, new LambdaUpdateWrapper<CookPosts>()
                    .eq(CookPosts::getId, postId)
                    .setSql("favorite_count = GREATEST(COALESCE(favorite_count, 0) + " + delta + ", 0)"));
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public CookPosts createPost(CreatePostRequest request) {
        Long userId = requireUserId();

        CookPosts post = new CookPosts();
        post.setUserId(userId);
        post.setContent(request.getContent());
        
        // 处理媒体资源
        if (request.getMediaIds() != null && !request.getMediaIds().isEmpty()) {
            try {
                post.setMediaIdsJson(objectMapper.writeValueAsString(request.getMediaIds()));
            } catch (Exception e) {
                throw new ServiceException("媒体资源ID序列化失败");
            }
        }

        // 处理话题标签
        String sourceType = "normal";
        if (request.getTopics() != null && !request.getTopics().isEmpty()) {
            try {
                post.setTopicsJson(objectMapper.writeValueAsString(request.getTopics()));
                // 判断是否包含"打卡"话题
                if (request.getTopics().contains("打卡")) {
                    sourceType = "checkin";
                }
            } catch (Exception e) {
                throw new ServiceException("话题标签序列化失败");
            }
        }
        post.setSourceType(sourceType);

        // 关联菜谱
        if (request.getRelatedRecipeId() != null) {
            post.setRelatedRecipeId(request.getRelatedRecipeId());
        }

        // 位置信息
        if (request.getLocation() != null && !request.getLocation().isEmpty()) {
            post.setLocation(request.getLocation());
        }

        // 可见性
        String visibility = request.getVisibility();
        if (visibility == null || visibility.isEmpty()) {
            visibility = "public";
        }
        post.setVisibility(visibility);

        // 状态：默认待审核，需管理员审核通过后才能发布
        post.setStatus("pending");
        post.setLikeCount(0);
        post.setFavoriteCount(0);
        post.setCommentCount(0);
        post.setCreatedAt(new Date());
        post.setUpdatedAt(new Date());

        baseMapper.insert(post);
        return post;
    }

    @Override
    public boolean hasCheckinToday(Long userId, Date date) {
        if (userId == null || date == null) {
            return false;
        }

        // 构建日期范围：当天0点到第二天0点
        java.sql.Date sqlDate = new java.sql.Date(date.getTime());
        
        LambdaQueryWrapper<CookPosts> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CookPosts::getUserId, userId)
               .eq(CookPosts::getSourceType, "checkin")
               .eq(CookPosts::getStatus, "published")
               .isNull(CookPosts::getDeletedAt)
               .apply("DATE(created_at) = {0}", sqlDate);

        return baseMapper.selectCount(wrapper) > 0;
    }

    @Override
    public IPage<CookPostVO> pageMyPosts(String reviewStatus, Integer pageNum, Integer pageSize) {
        Long userId = requireUserId();

        Page<CookPosts> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CookPosts> wrapper = new LambdaQueryWrapper<CookPosts>()
                .eq(CookPosts::getUserId, userId)
                .isNull(CookPosts::getDeletedAt);

        // 按状态筛选
        if (reviewStatus != null && !reviewStatus.isEmpty()) {
            wrapper.eq(CookPosts::getStatus, reviewStatus);
        }

        // 按时间倒序
        wrapper.orderByDesc(CookPosts::getCreatedAt);

        IPage<CookPosts> postPage = baseMapper.selectPage(page, wrapper);
        List<CookPosts> records = postPage.getRecords();
        if (records.isEmpty()) {
            return new Page<>(postPage.getCurrent(), postPage.getSize(), postPage.getTotal());
        }

        // 批量查询用户信息
        Set<Long> userIds = records.stream().map(CookPosts::getUserId).collect(Collectors.toSet());
        Map<Long, CookUsers> userMap = cookUsersMapper.selectBatchIds(userIds)
                .stream().collect(Collectors.toMap(CookUsers::getId, u -> u));

        // 批量查询关联菜谱版本及封面媒体资源
        Set<Long> recipeIds = records.stream()
                .map(CookPosts::getRelatedRecipeId)
                .filter(id -> id != null)
                .collect(Collectors.toSet());
        Map<Long, CookRecipeVersions> versionMap = Map.of();
        Map<Long, MediaAsset> mediaMap = Map.of();
        if (!recipeIds.isEmpty()) {
            List<CookRecipeVersions> versions = cookRecipeVersionsMapper.selectList(
                    new LambdaQueryWrapper<CookRecipeVersions>()
                            .select(CookRecipeVersions::getRecipeId, CookRecipeVersions::getTitle, CookRecipeVersions::getCoverMediaId)
                            .in(CookRecipeVersions::getRecipeId, recipeIds)
                            .orderByDesc(CookRecipeVersions::getVersionNo));
            versionMap = versions.stream().collect(Collectors.toMap(
                    CookRecipeVersions::getRecipeId,
                    v -> v,
                    (first, ignored) -> first));
            Set<Long> mediaIds = versions.stream()
                    .map(CookRecipeVersions::getCoverMediaId)
                    .filter(id -> id != null)
                    .collect(Collectors.toSet());
            if (!mediaIds.isEmpty()) {
                mediaMap = operationMapper.selectMediaByIds(List.copyOf(mediaIds))
                        .stream().collect(Collectors.toMap(MediaAsset::getId, m -> m));
            }
        }

        // 批量查询动态配图媒体资源
        Set<Long> postMediaIds = records.stream()
                .map(p -> parseMediaIds(p.getMediaIdsJson()))
                .flatMap(List::stream)
                .collect(Collectors.toSet());
        if (!postMediaIds.isEmpty()) {
            Map<Long, MediaAsset> postMediaMap = operationMapper.selectMediaByIds(List.copyOf(postMediaIds))
                    .stream().collect(Collectors.toMap(MediaAsset::getId, m -> m));
            if (mediaMap.isEmpty()) {
                mediaMap = postMediaMap;
            } else {
                mediaMap = new java.util.HashMap<>(mediaMap);
                mediaMap.putAll(postMediaMap);
            }
        }

        final Map<Long, CookRecipeVersions> finalVersionMap = versionMap;
        final Map<Long, MediaAsset> finalMediaMap = mediaMap;
        IPage<CookPostVO> voPage = new Page<>(postPage.getCurrent(), postPage.getSize(), postPage.getTotal());
        List<CookPostVO> voList = records.stream()
                .map(p -> toVO(p, userMap, finalVersionMap, finalMediaMap))
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        return voPage;
    }

    @Override
    public CookPostVO updatePost(Long id, CreatePostRequest request) {
        Long userId = requireUserId();
        
        CookPosts post = baseMapper.selectById(id);
        if (post == null || post.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }
        
        if (!userId.equals(post.getUserId())) {
            throw new ServiceException("无权限修改该动态");
        }
        
        // 更新内容
        post.setContent(request.getContent());
        post.setMediaIdsJson(request.getMediaIds() != null ? JSON.toJSONString(request.getMediaIds()) : null);
        post.setRelatedRecipeId(request.getRelatedRecipeId());
        post.setTopicsJson(request.getTopics() != null ? JSON.toJSONString(request.getTopics()) : null);
        post.setLocation(request.getLocation());
        post.setVisibility(request.getVisibility() != null ? request.getVisibility() : "public");
        post.setUpdatedAt(new Date());
        
        baseMapper.updateById(post);
        
        // 构造返回VO，含菜谱信息
        Map<Long, CookRecipeVersions> versionMap = Map.of();
        Map<Long, MediaAsset> mediaMap = Map.of();
        if (post.getRelatedRecipeId() != null) {
            CookRecipeVersions version = cookRecipeVersionsMapper.selectOne(
                    new LambdaQueryWrapper<CookRecipeVersions>()
                            .select(CookRecipeVersions::getRecipeId, CookRecipeVersions::getTitle, CookRecipeVersions::getCoverMediaId)
                            .eq(CookRecipeVersions::getRecipeId, post.getRelatedRecipeId())
                            .orderByDesc(CookRecipeVersions::getVersionNo)
                            .last("LIMIT 1"));
            if (version != null) {
                versionMap = Map.of(version.getRecipeId(), version);
                if (version.getCoverMediaId() != null) {
                    MediaAsset media = operationMapper.selectMediaById(version.getCoverMediaId());
                    if (media != null) {
                        mediaMap = Map.of(media.getId(), media);
                    }
                }
            }
        }
        return toVO(post, Map.of(), versionMap, mediaMap);
    }

    @Override
    public CookPostVO resubmitPost(Long id, CreatePostRequest request) {
        Long userId = requireUserId();
        
        CookPosts post = baseMapper.selectById(id);
        if (post == null || post.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }
        
        if (!userId.equals(post.getUserId())) {
            throw new ServiceException("无权限修改该动态");
        }
        
        if (!"rejected".equals(post.getStatus())) {
            throw new ServiceException("只有已驳回的动态才能修改重发");
        }
        
        // 更新内容
        post.setContent(request.getContent());
        post.setMediaIdsJson(request.getMediaIds() != null ? JSON.toJSONString(request.getMediaIds()) : null);
        post.setRelatedRecipeId(request.getRelatedRecipeId());
        post.setTopicsJson(request.getTopics() != null ? JSON.toJSONString(request.getTopics()) : null);
        post.setLocation(request.getLocation());
        post.setVisibility(request.getVisibility() != null ? request.getVisibility() : "public");
        
        // 重置状态为待审核，清空驳回原因
        post.setStatus("pending");
        post.setRejectReason(null);
        post.setUpdatedAt(new Date());
        
        baseMapper.updateById(post);
        
        // 构造返回VO，含菜谱信息
        Map<Long, CookRecipeVersions> versionMap = Map.of();
        Map<Long, MediaAsset> mediaMap = Map.of();
        if (post.getRelatedRecipeId() != null) {
            CookRecipeVersions version = cookRecipeVersionsMapper.selectOne(
                    new LambdaQueryWrapper<CookRecipeVersions>()
                            .select(CookRecipeVersions::getRecipeId, CookRecipeVersions::getTitle, CookRecipeVersions::getCoverMediaId)
                            .eq(CookRecipeVersions::getRecipeId, post.getRelatedRecipeId())
                            .orderByDesc(CookRecipeVersions::getVersionNo)
                            .last("LIMIT 1"));
            if (version != null) {
                versionMap = Map.of(version.getRecipeId(), version);
                if (version.getCoverMediaId() != null) {
                    MediaAsset media = operationMapper.selectMediaById(version.getCoverMediaId());
                    if (media != null) {
                        mediaMap = Map.of(media.getId(), media);
                    }
                }
            }
        }
        return toVO(post, Map.of(), versionMap, mediaMap);
    }

    @Override
    public void deletePost(Long id) {
        Long userId = requireUserId();
        
        CookPosts post = baseMapper.selectById(id);
        if (post == null || post.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }
        
        if (!userId.equals(post.getUserId())) {
            throw new ServiceException("无权限删除该动态");
        }
        
        // 软删除
        post.setDeletedAt(new Date());
        post.setUpdatedAt(new Date());
        baseMapper.updateById(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawPost(Long id) {
        Long userId = requireUserId();

        CookPosts post = baseMapper.selectById(id);
        if (post == null || post.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }

        if (!userId.equals(post.getUserId())) {
            throw new ServiceException("无权限撤回该动态");
        }

        if (!"pending".equals(post.getStatus())) {
            throw new ServiceException("仅审核中的动态可撤回");
        }

        // 撤回：将审核中的动态软删除
        post.setDeletedAt(new Date());
        post.setUpdatedAt(new Date());
        baseMapper.updateById(post);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void blockPost(Long id, String reason) {
        // 屏蔽动态（举报模块专用，不走审核流程）
        CookPosts post = baseMapper.selectById(id);
        if (post == null || post.getDeletedAt() != null) {
            throw new ServiceException("动态不存在");
        }
        post.setStatus("rejected");
        post.setBlockReason(reason);
        post.setUpdatedAt(new Date());
        baseMapper.updateById(post);
    }
}
