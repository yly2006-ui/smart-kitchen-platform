package com.ruoyi.cook.recipe.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.redis.service.RedisService;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.ruoyi.cook.common.security.CookSecurityHelper;
import com.ruoyi.cook.operation.domain.MediaAsset;
import com.ruoyi.cook.operation.mapper.OperationMapper;
import com.ruoyi.cook.recipe.domain.CookCategories;
import com.ruoyi.cook.recipe.domain.CookRecipeVersions;
import com.ruoyi.cook.recipe.domain.CookRecipes;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeAdminDTO;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeRejectDTO;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeUserDTO;
import com.ruoyi.cook.recipe.domain.model.Step;
import com.ruoyi.cook.recipe.domain.vo.*;
import com.ruoyi.cook.recipe.mapping.CookRecipeMapping;
import com.ruoyi.cook.recipe.mapper.CookRecipeVersionsMapper;
import com.ruoyi.cook.recipe.mapper.CookRecipesMapper;
import com.ruoyi.cook.recipe.mapper.SysUserMapper;
import com.ruoyi.cook.recipe.service.ICookCategoriesService;
import com.ruoyi.cook.recipe.service.ICookRecipesService;
import com.ruoyi.cook.interaction.domain.CookContentInteractions;
import com.ruoyi.cook.interaction.mapper.CookContentInteractionsMapper;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import com.ruoyi.cook.message.service.IChatService;
import com.ruoyi.cook.message.websocket.ChatWebSocketHandler;
import com.ruoyi.cook.message.vo.ChatMessageVo;
import com.ruoyi.cook.message.vo.GroupChatMessageVo;
import com.ruoyi.cook.message.vo.ChatConversationVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.time.Year;

@Service
/**
 * 菜谱业务实现类，处理菜谱的增删改查、互动等业务逻辑
 */
public class CookRecipesServiceImpl extends ServiceImpl<CookRecipesMapper, CookRecipes> implements ICookRecipesService {

    // 分类分组常量：前端按此顺序展示
    private static final Map<String, String> GROUP_NAMES = Map.of(
            "chinese", "中华菜系",
            "scene", "场景分类",
            "more", "更多分类"
    );

    // 难度映射：DB 存英文 key，VO 转中文名
    private static final Map<String, String> DIFFICULTY_NAMES = Map.of(
            "easy", "简单",
            "medium", "中等",
            "hard", "困难"
    );

    @Autowired
    private ICookCategoriesService cookCategoriesService;

    @Autowired
    private CookRecipeVersionsMapper cookRecipeVersionsMapper;

    @Autowired
    private OperationMapper operationMapper;

    @Autowired
    private CookContentInteractionsMapper cookContentInteractionsMapper;

    @Autowired
    private CookUsersMapper cookUsersMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    @Lazy
    private IChatService chatService;

    @Autowired
    @Lazy
    private ChatWebSocketHandler chatWebSocketHandler;

    @Autowired
    private RedisService redisService;

    // === 分类（用户端：查分类列表和分组，用于首页和更多分类页） ===

    @Override
    // 查全部分类列表，附带每个分类下已发布菜谱数
    public List<CookCategoryVO> listCategoryItems() {
        // 统计每个分类下已发布的菜谱数，和分类信息一起返回
        Map<String, Long> countMap = loadPublishedRecipeCountMap();
        return cookCategoriesService.lambdaQuery()
                .eq(CookCategories::getStatus, "enabled")
                .isNull(CookCategories::getDeletedAt)
                .orderByAsc(CookCategories::getSortNo)
                .list()
                .stream()
                .map(c -> toCategoryVO(c, countMap))
                .toList();
    }

    @Override
    // 查全部分类并按分组编码分组（中华菜系→场景分类→更多分类）
    public List<CookCategoryGroupVO> listCategoryGroups() {
        // 按 groupCode 分组后按固定顺序输出（中华菜系→场景分类→更多分类）
        Map<String, List<CookCategoryVO>> grouped = listCategoryItems().stream()
                .collect(Collectors.groupingBy(c -> StringUtils.hasText(c.getGroupCode()) ? c.getGroupCode() : "more"));

        return List.of("chinese", "scene", "more").stream()
                .filter(grouped::containsKey)
                .map(groupCode -> {
                    CookCategoryGroupVO groupVO = new CookCategoryGroupVO();
                    groupVO.setGroupCode(groupCode);
                    groupVO.setGroupName(GROUP_NAMES.getOrDefault(groupCode, groupCode));
                    groupVO.setItems(grouped.get(groupCode));
                    return groupVO;
                })
                .toList();
    }

    // 统计每个分类下已上架+审核通过的菜谱数
    private Map<String, Long> loadPublishedRecipeCountMap() {
        return baseMapper.selectMaps(new QueryWrapper<CookRecipes>()
                        .select("category_code, COUNT(*) as recipe_count")
                        .isNotNull("category_code")
                        .isNull("deleted_at")
                        .eq("publish_status", "online")
                        .eq("review_status", "published")
                        .groupBy("category_code"))
                .stream()
                .collect(Collectors.toMap(
                        row -> (String) row.get("category_code"),
                        row -> (Long) row.get("recipe_count")
                ));
    }

    private CookCategoryVO toCategoryVO(CookCategories category, Map<String, Long> countMap) {
        String groupCode = StringUtils.hasText(category.getGroupCode()) ? category.getGroupCode() : "more";
        CookCategoryVO vo = new CookCategoryVO();
        vo.setCategoryCode(category.getCategoryCode());
        vo.setCategoryName(category.getName());
        vo.setGroupCode(groupCode);
        vo.setGroupName(GROUP_NAMES.getOrDefault(groupCode, groupCode));
        vo.setIcon(category.getIcon());
        vo.setColor(category.getColor());
        vo.setRecipeCount(countMap.getOrDefault(category.getCategoryCode(), 0L));
        return vo;
    }

    // === 管理端（CRUD + 批量删除，直接发布无需审核） ===

    @Override
    // 管理端菜谱列表分页：从 versions 表查标题/难度匹配，再查 recipes 主表组装 VO
    public IPage<CookRecipeAdminListVO> pageAdmin(Integer pageNum, Integer pageSize,
                                                  String keyword, String categoryCode,
                                                  String difficulty, String publishStatus) {
        // keyword 和 difficulty 存在 versions 表（标题/难度），
        // recipes 主表没有这些字段，需要先查 versions 捞出匹配的 recipeId，再查 recipes 分页
        Set<Long> filterRecipeIds = null;
        if (StringUtils.hasText(keyword) || StringUtils.hasText(difficulty)) {
            List<CookRecipeVersions> versions = cookRecipeVersionsMapper.selectList(
                    new LambdaQueryWrapper<CookRecipeVersions>()
                            .select(CookRecipeVersions::getRecipeId, CookRecipeVersions::getTitle, CookRecipeVersions::getDifficulty));
            filterRecipeIds = versions.stream()
                    .filter(v -> !StringUtils.hasText(keyword) || v.getTitle().contains(keyword))
                    .filter(v -> !StringUtils.hasText(difficulty) || difficulty.equals(v.getDifficulty()))
                    .map(CookRecipeVersions::getRecipeId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(HashSet::new));

            // 关键词同时匹配作者昵称（OR 逻辑）
            if (StringUtils.hasText(keyword)) {
                List<Long> matchedAuthorIds = cookUsersMapper.selectList(
                        new LambdaQueryWrapper<CookUsers>()
                                .select(CookUsers::getId)
                                .like(CookUsers::getNickname, keyword))
                        .stream().map(CookUsers::getId).toList();
                if (!matchedAuthorIds.isEmpty()) {
                    List<Long> recipeIdsByAuthor = baseMapper.selectList(
                            new LambdaQueryWrapper<CookRecipes>()
                                    .select(CookRecipes::getId)
                                    .isNull(CookRecipes::getDeletedAt)
                                    .in(CookRecipes::getAuthorId, matchedAuthorIds))
                            .stream().map(CookRecipes::getId).toList();
                    filterRecipeIds.addAll(recipeIdsByAuthor);
                }
            }

            // 关键词同时匹配食材名称（OR 逻辑）
            // 使用 apply 原生SQL绕过 JacksonTypeHandler 对复杂类型的 WHERE 生成限制
            if (StringUtils.hasText(keyword)) {
                List<Long> matchedIngredientIds = cookRecipeVersionsMapper.selectList(
                        new LambdaQueryWrapper<CookRecipeVersions>()
                                .select(CookRecipeVersions::getRecipeId)
                                .isNull(CookRecipeVersions::getDeletedAt)
                                .apply("ingredients_json LIKE {0}", "%" + keyword + "%"))
                        .stream()
                        .map(CookRecipeVersions::getRecipeId)
                        .filter(Objects::nonNull)
                        .toList();
                filterRecipeIds.addAll(matchedIngredientIds);
            }
        }

        Page<CookRecipes> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CookRecipes> wrapper = new LambdaQueryWrapper<CookRecipes>()
                .isNull(CookRecipes::getDeletedAt);

        if (StringUtils.hasText(categoryCode)) {
            wrapper.eq(CookRecipes::getCategoryCode, categoryCode);
        }
        if (StringUtils.hasText(publishStatus)) {
            wrapper.eq(CookRecipes::getPublishStatus, publishStatus);
        }
        if (filterRecipeIds != null) {
            if (filterRecipeIds.isEmpty()) {
                return new Page<>(pageNum, pageSize, 0);
            }
            wrapper.in(CookRecipes::getId, filterRecipeIds);
        }
        wrapper.orderByDesc(CookRecipes::getCreatedAt);

        Page<CookRecipes> recipePage = baseMapper.selectPage(page, wrapper);

        // 批量加载避免 N+1：版本信息、分类名、封面 URL
        List<Long> recipeIds = recipePage.getRecords().stream().map(CookRecipes::getId).toList();
        Map<Long, CookRecipeVersions> versionMap = batchLoadVersions(recipeIds);
        Map<String, String> categoryNameMap = loadCategoryNameMap();
        Map<String, String> categoryColorMap = loadCategoryColorMap();
        Map<String, String> categoryIconMap = loadCategoryIconMap();

        List<CookRecipeAdminListVO> voList = recipePage.getRecords().stream().map(r -> {
            CookRecipeAdminListVO vo = CookRecipeMapping.INSTANCE.recipeToAdminListVO(r);
            vo.setCategoryName(r.getCategoryCode() != null ? categoryNameMap.getOrDefault(r.getCategoryCode(), r.getCategoryCode()) : "未分类");
            vo.setCategoryColor(categoryColorMap.get(r.getCategoryCode()));
            vo.setCategoryIcon(categoryIconMap.get(r.getCategoryCode()));
            CookRecipeVersions v = versionMap.get(r.getId());
            if (v != null) {
                vo.setTitle(v.getTitle());
                vo.setCoverMediaId(v.getCoverMediaId());
                vo.setDifficulty(v.getDifficulty());
                vo.setDifficultyName(DIFFICULTY_NAMES.getOrDefault(v.getDifficulty(), v.getDifficulty()));
                vo.setCookTime(v.getCookTime());
                vo.setCoverUrl(resolveCoverUrl(v.getCoverMediaId()));
            }
            return vo;
        }).toList();

        Page<CookRecipeAdminListVO> resultPage = new Page<>(recipePage.getCurrent(), recipePage.getSize(), recipePage.getTotal());
        resultPage.setRecords(voList);
        return resultPage;
    }

    @Override
    // 管理端菜谱详情：查主表 + 当前版本内容 + 作者信息
    public CookRecipeAdminDetailVO getAdminDetail(Long id) {
        CookRecipes r = baseMapper.selectById(id);
        if (r == null || r.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }

        CookRecipeAdminDetailVO vo = CookRecipeMapping.INSTANCE.recipeToAdminDetailVO(r);

        // 管理端展示当前版本内容（标题/食材/步骤等都在 versions 表）
        if (r.getCurrentVersionId() != null) {
            CookRecipeVersions v = cookRecipeVersionsMapper.selectById(r.getCurrentVersionId());
            if (v != null) {
                vo.setVersionNo(v.getVersionNo());
                vo.setTitle(v.getTitle());
                vo.setCoverMediaId(v.getCoverMediaId());
                vo.setIntro(v.getIntro());
                vo.setDifficulty(v.getDifficulty());
                vo.setCookTime(v.getCookTime());
                vo.setServing(v.getServing());
                vo.setIngredientsJson(v.getIngredientsJson());
                vo.setStepsJson(v.getStepsJson());
                resolveStepImages(vo.getStepsJson());
                vo.setTipsJson(v.getTipsJson());
                vo.setVideoJson(v.getVideoJson());
                vo.setRejectReason(v.getRejectReason());
                vo.setSupplementaryNote(v.getSupplementaryNote());
                vo.setCoverUrl(resolveCoverUrl(v.getCoverMediaId()));
            }
        }

        Map<String, String> categoryNameMap = loadCategoryNameMap();
        Map<String, String> categoryColorMap = loadCategoryColorMap();
        Map<String, String> categoryIconMap = loadCategoryIconMap();
        vo.setCategoryName(r.getCategoryCode() != null ? categoryNameMap.getOrDefault(r.getCategoryCode(), r.getCategoryCode()) : "未分类");
        vo.setCategoryColor(categoryColorMap.get(r.getCategoryCode()));
        vo.setCategoryIcon(categoryIconMap.get(r.getCategoryCode()));
        resolveAuthor(r.getAuthorId(), vo::setAuthorName, vo::setAuthorAvatarUrl);

        return vo;
    }

    // 生成菜谱编号 R20260001 格式（按年自增）
    private String generateRecipeNo() {
        String prefix = "R" + Year.now();
        String maxNo = baseMapper.selectObjs(new QueryWrapper<CookRecipes>()
                .select("MAX(recipe_no)")
                .likeRight("recipe_no", prefix)).stream()
                .findFirst().map(Object::toString).orElse(null);
        int seq = maxNo != null ? Integer.parseInt(maxNo.substring(prefix.length())) + 1 : 1;
        return prefix + String.format("%04d", seq);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createAdmin(CookRecipeAdminDTO dto) {
        validateSteps(dto.getStepsJson());
        // 管理端新增：直接 published + online，无需审核
        Long userId = requireUserId();
        CookRecipes recipe = CookRecipeMapping.INSTANCE.adminDtoToRecipe(dto);
        recipe.setRecipeNo(generateRecipeNo());
        recipe.setAuthorId(userId);
        recipe.setReviewStatus("published");
        // 管理端新增默认上架，前端可传 publishStatus 覆盖
        if (dto.getPublishStatus() == null) {
            recipe.setPublishStatus("online");
        }
        recipe.setLikeCount(0);
        recipe.setFavoriteCount(0);
        recipe.setCommentCount(0);
        recipe.setCreatedAt(new Date());
        baseMapper.insert(recipe);

        // 同步写一条版本记录
        CookRecipeVersions version = CookRecipeMapping.INSTANCE.adminDtoToVersion(dto);
        version.setRecipeId(recipe.getId());
        version.setAuthorId(userId);
        version.setVersionNo(1);
        version.setStatus("published");
        version.setCreatedAt(new Date());
        cookRecipeVersionsMapper.insert(version);

        // 回写 currentVersionId 建立关联
        recipe.setCurrentVersionId(version.getId());
        baseMapper.updateById(recipe);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAdminBatch(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择要删除的菜谱");
        }
        Date now = new Date();
        boolean updated = lambdaUpdate()
                .in(CookRecipes::getId, ids)
                .isNull(CookRecipes::getDeletedAt)
                .set(CookRecipes::getDeletedAt, now)
                .set(CookRecipes::getUpdatedAt, now)
                .update();
        if (!updated) {
            throw new ServiceException("未找到可删除的菜谱");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateAdmin(Long id, CookRecipeAdminDTO dto) {
        CookRecipes recipe = baseMapper.selectById(id);
        if (recipe == null || recipe.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }
        validateSteps(dto.getStepsJson());

        // 管理端只能改 categoryCode 和 publishStatus（上下架），不能改 reviewStatus
        // 真正的内容存在 versions 表，一并覆盖更新
        recipe.setCategoryCode(dto.getCategoryCode());
        if (StringUtils.hasText(dto.getPublishStatus())) {
            recipe.setPublishStatus(dto.getPublishStatus());
        }
        recipe.setUpdatedAt(new Date());
        baseMapper.updateById(recipe);

        // 直接覆盖当前版本（管理端免审核）
        CookRecipeVersions version = CookRecipeMapping.INSTANCE.adminDtoToVersion(dto);
        version.setId(recipe.getCurrentVersionId());
        version.setUpdatedAt(new Date());
        cookRecipeVersionsMapper.updateById(version);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteAdmin(Long id) {
        CookRecipes recipe = baseMapper.selectById(id);
        if (recipe == null || recipe.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }
        recipe.setDeletedAt(new Date());
        baseMapper.updateById(recipe);
    }

    // ========== 审核 ==========

    @Override
    public CookReviewStatsVO reviewStats() {
        long pending = baseMapper.selectCount(new LambdaQueryWrapper<CookRecipes>()
                .isNull(CookRecipes::getDeletedAt).eq(CookRecipes::getReviewStatus, "pending"));
        long published = baseMapper.selectCount(new LambdaQueryWrapper<CookRecipes>()
                .isNull(CookRecipes::getDeletedAt).eq(CookRecipes::getReviewStatus, "published"));
        long rejected = baseMapper.selectCount(new LambdaQueryWrapper<CookRecipes>()
                .isNull(CookRecipes::getDeletedAt).eq(CookRecipes::getReviewStatus, "rejected"));

        CookReviewStatsVO vo = new CookReviewStatsVO();
        vo.setPendingCount(pending);
        vo.setApprovedCount(published);
        vo.setRejectedCount(rejected);
        long total = pending + published + rejected;
        vo.setPassRate(total > 0 ? String.format("%.1f%%", published * 100.0 / total) : "0%");
        return vo;
    }

    @Override
    public IPage<CookRecipeReviewVO> pageReview(Integer pageNum, Integer pageSize,
                                                 String keyword, String categoryCode,
                                                 String reviewStatus) {
        // 关键词搜索：同时匹配菜谱标题 + 作者昵称（OR 逻辑）
        Set<Long> filterRecipeIds = null;
        if (StringUtils.hasText(keyword)) {
            List<CookRecipeVersions> versions = cookRecipeVersionsMapper.selectList(null);
            filterRecipeIds = versions.stream()
                    .filter(v -> v.getTitle() != null && v.getTitle().contains(keyword))
                    .map(CookRecipeVersions::getRecipeId)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toCollection(HashSet::new));

            List<Long> matchedAuthorIds = cookUsersMapper.selectList(
                    new LambdaQueryWrapper<CookUsers>()
                            .select(CookUsers::getId)
                            .like(CookUsers::getNickname, keyword))
                    .stream().map(CookUsers::getId).toList();
            if (!matchedAuthorIds.isEmpty()) {
                List<Long> recipeIdsByAuthor = baseMapper.selectList(
                        new LambdaQueryWrapper<CookRecipes>()
                                .select(CookRecipes::getId)
                                .isNull(CookRecipes::getDeletedAt)
                                .in(CookRecipes::getAuthorId, matchedAuthorIds))
                        .stream().map(CookRecipes::getId).toList();
                filterRecipeIds.addAll(recipeIdsByAuthor);
            }
        }

        Page<CookRecipes> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CookRecipes> wrapper = new LambdaQueryWrapper<CookRecipes>()
                .isNull(CookRecipes::getDeletedAt);

        if (StringUtils.hasText(categoryCode)) {
            wrapper.eq(CookRecipes::getCategoryCode, categoryCode);
        }
        // 不传 reviewStatus 时默认查 pending/published/rejected，排除草稿
        if (StringUtils.hasText(reviewStatus)) {
            wrapper.eq(CookRecipes::getReviewStatus, reviewStatus);
        } else {
            wrapper.in(CookRecipes::getReviewStatus, "pending", "published", "rejected");
        }
        if (filterRecipeIds != null) {
            if (filterRecipeIds.isEmpty()) return new Page<>(pageNum, pageSize, 0);
            wrapper.in(CookRecipes::getId, filterRecipeIds);
        }
        wrapper.orderByDesc(CookRecipes::getCreatedAt);

        Page<CookRecipes> recipePage = baseMapper.selectPage(page, wrapper);
        List<Long> recipeIds = recipePage.getRecords().stream().map(CookRecipes::getId).toList();
        Map<Long, CookRecipeVersions> versionMap = batchLoadVersions(recipeIds);
        Map<String, String> categoryNameMap = loadCategoryNameMap();
        Map<String, String> categoryColorMap = loadCategoryColorMap();
        Map<String, String> categoryIconMap = loadCategoryIconMap();

        // 审核列表需要展示作者名和头像
        List<Long> authorIds = recipePage.getRecords().stream()
                .map(CookRecipes::getAuthorId).filter(Objects::nonNull).distinct().toList();
        Map<Long, CookUsers> userMap = batchLoadAuthorNames(authorIds);

        List<CookRecipeReviewVO> voList = recipePage.getRecords().stream().map(r -> {
            CookRecipeReviewVO vo = CookRecipeMapping.INSTANCE.recipeToReviewVO(r);
            CookUsers user = userMap.get(r.getAuthorId());
            if (user != null) {
                vo.setAuthorName(user.getNickname());
                vo.setAuthorAvatar(user.getAvatarUrl());
            } else {
                // fallback：管理端创建的菜谱 authorId 可能是 sys_user.user_id
                String sysName = sysUserMapper.selectNickNameById(r.getAuthorId());
                if (sysName != null) {
                    vo.setAuthorName(sysName);
                }
            }
            vo.setCategoryName(r.getCategoryCode() != null ? categoryNameMap.getOrDefault(r.getCategoryCode(), r.getCategoryCode()) : "未分类");
            vo.setCategoryColor(categoryColorMap.get(r.getCategoryCode()));
            vo.setCategoryIcon(categoryIconMap.get(r.getCategoryCode()));
            CookRecipeVersions v = versionMap.get(r.getId());
            if (v != null) {
                vo.setTitle(v.getTitle());
                vo.setDifficulty(v.getDifficulty());
                vo.setCoverUrl(resolveCoverUrl(v.getCoverMediaId()));
                vo.setRejectReason(v.getRejectReason());
                vo.setSupplementaryNote(v.getSupplementaryNote());
                vo.setHasVideo(v.getVideoJson() != null);
                vo.setStepCount(v.getStepsJson() != null ? v.getStepsJson().size() : 0);
            }
            return vo;
        }).toList();

        Page<CookRecipeReviewVO> resultPage = new Page<>(recipePage.getCurrent(), recipePage.getSize(), recipePage.getTotal());
        resultPage.setRecords(voList);
        return resultPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveReview(Long id) {
        // 审核通过 → reviewStatus=published + publishStatus=online 同时设置
        CookRecipes recipe = baseMapper.selectById(id);
        if (recipe == null || recipe.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }
        if (!"pending".equals(recipe.getReviewStatus())) {
            throw new ServiceException("仅待审核状态的菜谱可通过");
        }
        recipe.setReviewStatus("published");
        recipe.setPublishStatus("online");
        recipe.setUpdatedAt(new Date());
        baseMapper.updateById(recipe);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectReview(Long id, CookRecipeRejectDTO dto) {
        // 驳回 → reviewStatus=rejected + publishStatus=offline + 写入驳回原因
        CookRecipes recipe = baseMapper.selectById(id);
        if (recipe == null || recipe.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }
        if (!"pending".equals(recipe.getReviewStatus())) {
            throw new ServiceException("仅待审核状态的菜谱可驳回");
        }
        recipe.setReviewStatus("rejected");
        recipe.setPublishStatus("offline");
        recipe.setUpdatedAt(new Date());
        baseMapper.updateById(recipe);

        // 驳回原因写入当前版本的 rejectReason
        if (recipe.getCurrentVersionId() != null) {
            CookRecipeVersions version = new CookRecipeVersions();
            version.setId(recipe.getCurrentVersionId());
            version.setRejectReason(dto.getRejectReason());
            version.setSupplementaryNote(dto.getSupplementaryNote());
            version.setUpdatedAt(new Date());
            cookRecipeVersionsMapper.updateById(version);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void blockRecipe(Long id, String reason) {
        // 菜谱下架（举报模块专用，不走审核流程）
        // 仅修改 publishStatus 为 offline，不改变 reviewStatus
        CookRecipes recipe = baseMapper.selectById(id);
        if (recipe == null || recipe.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }
        recipe.setPublishStatus("offline");
        recipe.setUpdatedAt(new Date());
        baseMapper.updateById(recipe);
    }

    // ========== 用户端 ==========

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(CookRecipeUserDTO dto, String action) {
        // action=submit → 提交审核(pending)；draft → 存草稿
        boolean isSubmit = "submit".equals(action);
        if (isSubmit) {
            validateSteps(dto.getStepsJson());
        }
        Long userId = requireUserId();
        CookRecipes recipe = CookRecipeMapping.INSTANCE.userDtoToRecipe(dto);
        recipe.setRecipeNo(generateRecipeNo());
        recipe.setAuthorId(userId);
        recipe.setReviewStatus(isSubmit ? "pending" : "draft");
        recipe.setPublishStatus("offline");
        recipe.setLikeCount(0);
        recipe.setFavoriteCount(0);
        recipe.setCommentCount(0);
        recipe.setCreatedAt(new Date());
        baseMapper.insert(recipe);

        // 同时创建首个版本（versionNo=1），内容存版本表而非主表
        CookRecipeVersions version = CookRecipeMapping.INSTANCE.userDtoToVersion(dto);
        version.setRecipeId(recipe.getId());
        version.setAuthorId(userId);
        version.setVersionNo(1);
        version.setStatus(isSubmit ? "published" : "draft");
        version.setCreatedAt(new Date());
        cookRecipeVersionsMapper.insert(version);

        // 主表 currentVersionId 指向版本表首版
        recipe.setCurrentVersionId(version.getId());
        baseMapper.updateById(recipe);
    }

    @Override
    public IPage<CookRecipeUserListVO> pageUser(Integer pageNum, Integer pageSize, String reviewStatus) {
        // 查当前用户自己的菜谱列表（不含已删除），按创建时间倒序
        Long userId = requireUserId();
        Page<CookRecipes> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CookRecipes> wrapper = new LambdaQueryWrapper<CookRecipes>()
                .eq(CookRecipes::getAuthorId, userId)
                .isNull(CookRecipes::getDeletedAt)
                .orderByDesc(CookRecipes::getCreatedAt);

        if (StringUtils.hasText(reviewStatus)) {
            wrapper.eq(CookRecipes::getReviewStatus, reviewStatus);
        }

        Page<CookRecipes> recipePage = baseMapper.selectPage(page, wrapper);
        List<Long> recipeIds = recipePage.getRecords().stream().map(CookRecipes::getId).toList();
        Map<Long, CookRecipeVersions> versionMap = batchLoadVersions(recipeIds);
        Map<String, String> categoryNameMap = loadCategoryNameMap();
        Map<String, String> categoryColorMap = loadCategoryColorMap();
        Map<String, String> categoryIconMap = loadCategoryIconMap();

        List<CookRecipeUserListVO> voList = recipePage.getRecords().stream().map(r -> {
            CookRecipeUserListVO vo = CookRecipeMapping.INSTANCE.recipeToUserListVO(r);
            vo.setCategoryName(r.getCategoryCode() != null ? categoryNameMap.getOrDefault(r.getCategoryCode(), r.getCategoryCode()) : "未分类");
            vo.setCategoryColor(categoryColorMap.get(r.getCategoryCode()));
            vo.setCategoryIcon(categoryIconMap.get(r.getCategoryCode()));
            CookRecipeVersions v = versionMap.get(r.getId());
            if (v != null) {
                vo.setTitle(v.getTitle());
                vo.setCoverUrl(resolveCoverUrl(v.getCoverMediaId()));
                vo.setDifficulty(v.getDifficulty());
                vo.setDifficultyName(DIFFICULTY_NAMES.getOrDefault(v.getDifficulty(), v.getDifficulty()));
                vo.setCookTime(v.getCookTime());
                vo.setRejectReason(v.getRejectReason());
                vo.setSupplementaryNote(v.getSupplementaryNote());
            }
            return vo;
        }).toList();

        Page<CookRecipeUserListVO> resultPage = new Page<>(recipePage.getCurrent(), recipePage.getSize(), recipePage.getTotal());

        // 标记当前用户是否已点赞/收藏
        Long currentUserId = SecurityUtils.getUserId();
        if (currentUserId != null && !voList.isEmpty()) {
            List<Long> ids = voList.stream().map(CookRecipeUserListVO::getId).toList();
            Set<Long> likedIds = queryUserInteractions(currentUserId, "recipe", "like", ids);
            Set<Long> favoritedIds = queryUserInteractions(currentUserId, "recipe", "favorite", ids);
            for (CookRecipeUserListVO vo : voList) {
                vo.setIsLiked(likedIds.contains(vo.getId()));
                vo.setIsFavorited(favoritedIds.contains(vo.getId()));
            }
        }

        resultPage.setRecords(voList);
        return resultPage;
    }

    // 查询当前用户对一批目标对象的行为（用于填充 isLiked/isFavorited）
    private Set<Long> queryUserInteractions(Long userId, String targetType, String actionType, List<Long> targetIds) {
        List<CookContentInteractions> list = cookContentInteractionsMapper.selectList(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, targetType)
                        .eq(CookContentInteractions::getActionType, actionType)
                        .eq(CookContentInteractions::getStatus, "active")
                        .in(CookContentInteractions::getTargetId, targetIds));
        return list.stream().map(CookContentInteractions::getTargetId).collect(Collectors.toSet());
    }

    @Override
    public CookRecipeAdminDetailVO getUserDetail(Long id) {
        // 用户端详情：作者可看全部状态，非作者只能看已上架的
        CookRecipes r = baseMapper.selectById(id);
        if (r == null || r.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }
        Long currentUserId = SecurityUtils.getUserId();
        boolean isAuthor = currentUserId != null && currentUserId.equals(r.getAuthorId());
        if (!isAuthor) {
            boolean reviewPassed = "published".equals(r.getReviewStatus());
            boolean online = "online".equals(r.getPublishStatus());
            if (!reviewPassed || !online) {
                throw new ServiceException("菜谱不存在或已下架");
            }
        }

        CookRecipeAdminDetailVO vo = CookRecipeMapping.INSTANCE.recipeToAdminDetailVO(r);

        // 有草稿版本优先展示草稿（WIP），否则展示当前发布版本
        List<CookRecipeVersions> versions = cookRecipeVersionsMapper.selectList(
                new LambdaQueryWrapper<CookRecipeVersions>()
                        .eq(CookRecipeVersions::getRecipeId, r.getId())
                        .orderByDesc(CookRecipeVersions::getVersionNo));
        CookRecipeVersions draft = versions.stream()
                .filter(v -> "draft".equals(v.getStatus()))
                .findFirst().orElse(null);
        CookRecipeVersions display = draft != null ? draft :
                (r.getCurrentVersionId() != null ?
                 cookRecipeVersionsMapper.selectById(r.getCurrentVersionId()) : null);

        if (display != null) {
            vo.setVersionNo(display.getVersionNo());
            vo.setTitle(display.getTitle());
            vo.setCoverMediaId(display.getCoverMediaId());
            vo.setIntro(display.getIntro());
            vo.setDifficulty(display.getDifficulty());
            vo.setCookTime(display.getCookTime());
            vo.setServing(display.getServing());
            vo.setIngredientsJson(display.getIngredientsJson());
            vo.setStepsJson(display.getStepsJson());
            resolveStepImages(vo.getStepsJson());
            vo.setTipsJson(display.getTipsJson());
            vo.setVideoJson(display.getVideoJson());
            vo.setRejectReason(display.getRejectReason());
            vo.setSupplementaryNote(display.getSupplementaryNote());
            vo.setCoverUrl(resolveCoverUrl(display.getCoverMediaId()));
        }

        Map<String, String> categoryNameMap = loadCategoryNameMap();
        Map<String, String> categoryColorMap = loadCategoryColorMap();
        Map<String, String> categoryIconMap = loadCategoryIconMap();
        vo.setCategoryName(r.getCategoryCode() != null ? categoryNameMap.getOrDefault(r.getCategoryCode(), r.getCategoryCode()) : "未分类");
        vo.setCategoryColor(categoryColorMap.get(r.getCategoryCode()));
        vo.setCategoryIcon(categoryIconMap.get(r.getCategoryCode()));

        // 标记当前用户是否已点赞/收藏/关注
        if (currentUserId != null) {
            Set<Long> likedIds = queryUserInteractions(currentUserId, "recipe", "like", List.of(id));
            Set<Long> favoritedIds = queryUserInteractions(currentUserId, "recipe", "favorite", List.of(id));
            vo.setIsLiked(likedIds.contains(id));
            vo.setIsFavorited(favoritedIds.contains(id));
            if (vo.getAuthorId() != null && !vo.getAuthorId().equals(currentUserId)) {
                Set<Long> followedIds = queryUserInteractions(currentUserId, "user", "follow", List.of(vo.getAuthorId()));
                vo.setIsFollowed(followedIds.contains(vo.getAuthorId()));
            }
        }

        // 查询作者信息填充昵称和头像
        resolveAuthor(vo.getAuthorId(), vo::setAuthorName, vo::setAuthorAvatarUrl);

        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(Long id, CookRecipeUserDTO dto, String action) {
        // 用户更新菜谱：submit → 创建/更新版本后提交审核；draft → 仅存草稿
        CookRecipes recipe = baseMapper.selectById(id);
        if (recipe == null || recipe.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }
        Long userId = requireUserId();
        if (!recipe.getAuthorId().equals(userId)) {
            throw new ServiceException("无权操作");
        }

        boolean isSubmit = "submit".equals(action);
        List<CookRecipeVersions> versions = cookRecipeVersionsMapper.selectList(
                new LambdaQueryWrapper<CookRecipeVersions>()
                        .eq(CookRecipeVersions::getRecipeId, recipe.getId())
                        .orderByDesc(CookRecipeVersions::getVersionNo));
        CookRecipeVersions draft = versions.stream()
                .filter(v -> "draft".equals(v.getStatus()))
                .findFirst().orElse(null);
        int maxVersionNo = versions.stream()
                .mapToInt(v -> v.getVersionNo() != null ? v.getVersionNo() : 0)
                .max().orElse(0);

        if (isSubmit) {
            validateSteps(dto.getStepsJson());
            // 提交审核：有草稿则更新草稿并发布，无草稿则新建版本并发布
            CookRecipeVersions target = draft;
            if (target == null) {
                target = CookRecipeMapping.INSTANCE.userDtoToVersion(dto);
                target.setRecipeId(recipe.getId());
                target.setAuthorId(userId);
                target.setVersionNo(maxVersionNo + 1);
                target.setCreatedAt(new Date());
            } else {
                CookRecipeMapping.INSTANCE.updateVersionFromDto(dto, target);
            }
            target.setStatus("published");
            target.setUpdatedAt(new Date());





            if (target.getId() != null) {
                cookRecipeVersionsMapper.updateById(target);
            } else {
                cookRecipeVersionsMapper.insert(target);
            }

            // 提交后主表标记 pending（待审核），下架旧版本
            recipe.setCurrentVersionId(target.getId());
            recipe.setReviewStatus("pending");
            recipe.setPublishStatus("offline");
            recipe.setUpdatedAt(new Date());
            baseMapper.updateById(recipe);
        } else {
            // 存草稿：有则更新，无则新建，不改变主表 reviewStatus / publishStatus
            if (draft != null) {
                CookRecipeMapping.INSTANCE.updateVersionFromDto(dto, draft);
                draft.setUpdatedAt(new Date());
                cookRecipeVersionsMapper.updateById(draft);
            } else {
                CookRecipeVersions newVersion = CookRecipeMapping.INSTANCE.userDtoToVersion(dto);
                newVersion.setRecipeId(recipe.getId());
                newVersion.setAuthorId(userId);
                newVersion.setVersionNo(maxVersionNo + 1);
                newVersion.setStatus("draft");
                newVersion.setCreatedAt(new Date());
                cookRecipeVersionsMapper.insert(newVersion);
            }
        }
    }

    @Override
    // 分页查询当前用户收藏的菜谱
    public IPage<CookRecipeInteractionVO> pageFavorited(Integer pageNum, Integer pageSize) {
        return pageInteractions(pageNum, pageSize, "favorite");
    }

    @Override
    // 分页查询当前用户点赞的菜谱
    public IPage<CookRecipeInteractionVO> pageLiked(Integer pageNum, Integer pageSize) {
        return pageInteractions(pageNum, pageSize, "like");
    }

    // 通用查询：查用户 active 的点赞/收藏记录，分页返回（内存分页）
    private IPage<CookRecipeInteractionVO> pageInteractions(Integer pageNum, Integer pageSize, String actionType) {
        Long userId = requireUserId();

        List<CookContentInteractions> all = cookContentInteractionsMapper.selectList(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, "recipe")
                        .eq(CookContentInteractions::getActionType, actionType)
                        .eq(CookContentInteractions::getStatus, "active"));
        // 按互动时间倒排（DB 查出来无序，代码排序）
        all.sort((a, b) -> {
            if (a.getCreatedAt() == null) return 1;
            if (b.getCreatedAt() == null) return -1;
            return b.getCreatedAt().compareTo(a.getCreatedAt());
        });

        // 内存分页（数据量不大，简化实现）
        int total = all.size();
        int start = (pageNum - 1) * pageSize;
        if (start >= total) return new Page<>(pageNum, pageSize, total);
        int end = Math.min(start + pageSize, total);
        List<CookContentInteractions> pageList = all.subList(start, end);

        List<Long> recipeIds = pageList.stream()
                .map(CookContentInteractions::getTargetId).filter(Objects::nonNull).distinct().toList();

        Map<Long, CookRecipes> recipeMap = recipeIds.isEmpty() ? Map.of()
                : baseMapper.selectBatchIds(recipeIds).stream().collect(Collectors.toMap(CookRecipes::getId, r -> r));
        Map<Long, CookRecipeVersions> versionMap = batchLoadVersions(recipeIds);
        Map<String, String> categoryNameMap = loadCategoryNameMap();
        Map<String, String> categoryColorMap = loadCategoryColorMap();
        Map<String, String> categoryIconMap = loadCategoryIconMap();

        List<Long> authorIds = recipeMap.values().stream()
                .map(CookRecipes::getAuthorId).filter(Objects::nonNull).distinct().toList();
        Map<Long, CookUsers> userMap = batchLoadAuthorNames(authorIds);

        List<CookRecipeInteractionVO> voList = pageList.stream().map(interaction -> {
            CookRecipeInteractionVO vo = new CookRecipeInteractionVO();
            vo.setId(interaction.getTargetId());
            vo.setInteractionTime(interaction.getCreatedAt());

            CookRecipes r = recipeMap.get(interaction.getTargetId());
            if (r != null) {
                vo.setAuthorId(r.getAuthorId());
                vo.setCategoryCode(r.getCategoryCode());
                vo.setCategoryName(r.getCategoryCode() != null ? categoryNameMap.get(r.getCategoryCode()) : "未分类");
                vo.setCategoryColor(categoryColorMap.get(r.getCategoryCode()));
                vo.setCategoryIcon(categoryIconMap.get(r.getCategoryCode()));
                CookUsers user = userMap.get(r.getAuthorId());
                if (user != null) {
                    vo.setAuthorName(user.getNickname());
                }
            }
            CookRecipeVersions v = versionMap.get(interaction.getTargetId());
            if (v != null) {
                vo.setTitle(v.getTitle());
                vo.setCoverUrl(resolveCoverUrl(v.getCoverMediaId()));
                vo.setIntro(v.getIntro());
            }
            return vo;
        }).toList();

        Page<CookRecipeInteractionVO> result = new Page<>(pageNum, pageSize, total);
        result.setRecords(voList);
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void withdrawReview(Long id) {
        // 撤回提交：仅审核中(pending)可撤回为草稿(draft)
        CookRecipes recipe = baseMapper.selectById(id);
        if (recipe == null || recipe.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }
        Long userId = requireUserId();
        if (!recipe.getAuthorId().equals(userId)) {
            throw new ServiceException("无权操作");
        }
        if (!"pending".equals(recipe.getReviewStatus())) {
            throw new ServiceException("仅审核中的菜谱可撤回");
        }
        recipe.setReviewStatus("draft");
        recipe.setUpdatedAt(new Date());
        baseMapper.updateById(recipe);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        // 用户删除自己的菜谱（软删除）
        CookRecipes recipe = baseMapper.selectById(id);
        if (recipe == null || recipe.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }
        Long userId = requireUserId();
        if (!recipe.getAuthorId().equals(userId)) {
            throw new ServiceException("无权操作");
        }
        recipe.setDeletedAt(new Date());
        baseMapper.updateById(recipe);
    }

    @Override
    public IPage<CookRecipeRecommendedVO> pageRecommended(Integer pageNum, Integer pageSize, String excludeIds) {
        /*
         * 三因子评分排序：
         *
         * ① 分类 — 互动/关注中出现最多的 top3，匹配 +2 分
         * ② 难度 — 互动菜谱中占比过半的等级，匹配 +1 分
         * ③ 烹饪时间 — 与用户平均烹饪时间的相近度，0~1 分
         * ④ 热度 — like_count 作为同分兜底排序
         *
         * 流程：查行为 → 算偏好 → 候选池多路召回 → 排除已展示 → 三因子评分排序 → 偏移分页 → 组装 VO
         */
        Long userId = requireUserId();

        // 解析排除 ID
        Set<Long> excludeIdSet = parseExcludeIds(excludeIds);

        // 从 Redis 获取已推荐过的菜谱 ID（后端自动去重）
        Set<Long> seenIds = redisService.getCacheSet("recommended:seen:" + userId);
        if (seenIds == null) seenIds = new HashSet<>();

        // ========== 1. 查行为 ==========
        // 一次查出 like/favorite/follow，按 actionType 分流：
        //   like/favorite → interactedIds（菜谱 ID），follow → followedUserIds（用户 ID）
        List<CookContentInteractions> all = cookContentInteractionsMapper.selectList(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getStatus, "active")
                        .in(CookContentInteractions::getActionType, "like", "favorite", "follow"));
        Set<Long> interactedIds = all.stream()
                .filter(i -> "like".equals(i.getActionType()) || "favorite".equals(i.getActionType()))
                .map(CookContentInteractions::getTargetId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Set<Long> followedUserIds = all.stream()
                .filter(i -> "follow".equals(i.getActionType()))
                .map(CookContentInteractions::getTargetId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());

        // ========== 2. 偏好分类评分 ==========
        // 从互动菜谱 + 关注作者发布菜谱中统计频次最高的分类
        // 前 2 名 +3 分，3~5 名 +2 分，6~10 名 +1 分
        Map<String, Integer> categoryScores = buildCategoryScores(interactedIds, followedUserIds);
        Set<String> recommendCategories = categoryScores.keySet();

        // ========== 3. 偏好难度 + 平均烹饪时间 ==========
        // preferredDifficulty：某难度占比 >50% 才生效，否则不限制
        // avgCookTimeMinutes：互动菜谱的平均烹饪分钟数，用于第5步微调
        String preferredDifficulty = null;
        int avgCookTimeMinutes = 0;
        if (!interactedIds.isEmpty()) {
            List<CookRecipeVersions> likedVersions = cookRecipeVersionsMapper.selectList(
                    new LambdaQueryWrapper<CookRecipeVersions>()
                            .in(CookRecipeVersions::getRecipeId, interactedIds)
                            .isNull(CookRecipeVersions::getDeletedAt));
            // 统计互动菜谱的难度频次和烹饪时间均值，用于后续推荐评分
            Map<String, Long> diffFreq = new HashMap<>();
            int totalMin = 0, countMin = 0;
            for (CookRecipeVersions v : likedVersions) {
                if (v.getDifficulty() != null) diffFreq.merge(v.getDifficulty(), 1L, Long::sum);
                int min = parseCookTimeMinutes(v.getCookTime());
                if (min > 0) { totalMin += min; countMin++; }
            }
            if (!diffFreq.isEmpty()) {
                String top = diffFreq.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey).orElse(null);
                 // 计算 diffFreq 中所有难度的总出现次数
                long total = diffFreq.values().stream().mapToLong(Long::longValue).sum();
                // 偏好难度：diffFreq 中占比超过 50% 的最常出现的难度
                if (top != null && diffFreq.get(top) > total / 2) {
                    preferredDifficulty = top;
                }
            }
            if (countMin > 0) avgCookTimeMinutes = totalMin / countMin;
        }

        // ========== 4. 候选池多路召回 ==========
        // 三路并行：偏好分类 → 关注作者 → 热度兜底，合并去重
        // 候选池优先包含用户口味相关菜谱，确保三因子评分有效
        Set<Long> poolIds = new LinkedHashSet<>();

        // 4a. 偏好分类 — 用户最常互动的菜系，优先进入候选池
        if (!recommendCategories.isEmpty()) {
            baseMapper.selectList(
                    new LambdaQueryWrapper<CookRecipes>()
                            .isNull(CookRecipes::getDeletedAt)
                            .eq(CookRecipes::getPublishStatus, "online")
                            .eq(CookRecipes::getReviewStatus, "published")
                            .in(CookRecipes::getCategoryCode, recommendCategories)
                            .notIn(!interactedIds.isEmpty(), CookRecipes::getId, interactedIds)
                            .orderByDesc(CookRecipes::getLikeCount)
                            .last("LIMIT 100"))
                    .forEach(r -> poolIds.add(r.getId()));
        }

        // 4b. 关注作者 — 关注的人做的菜
        if (!followedUserIds.isEmpty()) {
            LambdaQueryWrapper<CookRecipes> q = new LambdaQueryWrapper<CookRecipes>()
                    .isNull(CookRecipes::getDeletedAt)
                    .eq(CookRecipes::getPublishStatus, "online")
                    .eq(CookRecipes::getReviewStatus, "published")
                    .in(CookRecipes::getAuthorId, followedUserIds)
                    .notIn(!interactedIds.isEmpty(), CookRecipes::getId, interactedIds)
                    .orderByDesc(CookRecipes::getLikeCount);
            if (!poolIds.isEmpty()) q.notIn(CookRecipes::getId, poolIds);
            baseMapper.selectList(q.last("LIMIT 60"))
                    .forEach(r -> poolIds.add(r.getId()));
        }

        // 4c. 热度兜底 — 填满候选池，冷启动用户全靠这路
        int poolSize = Math.min(Math.max(pageSize * 30, 200), 500);
        int need = poolSize - poolIds.size();
        if (need > 0) {
            LambdaQueryWrapper<CookRecipes> q = new LambdaQueryWrapper<CookRecipes>()
                    .isNull(CookRecipes::getDeletedAt)
                    .eq(CookRecipes::getPublishStatus, "online")
                    .eq(CookRecipes::getReviewStatus, "published")
                    .orderByDesc(CookRecipes::getLikeCount);
            if (!poolIds.isEmpty()) q.notIn(CookRecipes::getId, poolIds);
            baseMapper.selectList(q.last("LIMIT " + need))
                    .forEach(r -> poolIds.add(r.getId()));
        }

        // 4d. 排除已展示的菜谱（Redis 记录 + 前端传的 excludeIds）
        // 候选池不够 pageSize 时重置记录，让用户重新刷
        if (!seenIds.isEmpty()) {
            long overlap = poolIds.stream().filter(seenIds::contains).count();
            if (poolIds.size() - overlap < pageSize) {
                redisService.deleteObject("recommended:seen:" + userId);
                seenIds = new HashSet<>();
            }
        }
        if (!excludeIdSet.isEmpty() || !seenIds.isEmpty()) {
            Set<Long> allSeen = new HashSet<>(seenIds);
            allSeen.addAll(excludeIdSet);
            poolIds.removeAll(allSeen);
        }

        // 取出候选池完整数据
        List<CookRecipes> candidates = poolIds.isEmpty() ? Collections.emptyList()
                : baseMapper.selectList(new LambdaQueryWrapper<CookRecipes>().in(CookRecipes::getId, poolIds));

        // ========== 5. 评分排序 ==========
        // 分类分级匹配 +3/+2/+1 + 难度匹配 +1 + 时间相近度 0~1
        List<Long> recipeIds = candidates.stream().map(CookRecipes::getId).toList();
        Map<Long, CookRecipeVersions> versionMap = batchLoadVersions(recipeIds);
        int cookTarget = avgCookTimeMinutes;
        String diff = preferredDifficulty;

        candidates.sort((a, b) -> {
            double sa = scoreRecipe(a, versionMap.get(a.getId()), categoryScores, diff, cookTarget);
            double sb = scoreRecipe(b, versionMap.get(b.getId()), categoryScores, diff, cookTarget);
            int cmp = Double.compare(sb, sa);
            if (cmp == 0) return Long.compare(b.getLikeCount(), a.getLikeCount());
            return cmp;
        });

        // ========== 6. 分页切片 ==========
        // 按 pageNum/pageSize 偏移从精排后的候选池取数据，超出返回空列表
        int from = (pageNum - 1) * pageSize;
        int to = Math.min(from + pageSize, candidates.size());
        List<CookRecipes> pageRecords = from >= candidates.size()
                ? Collections.emptyList()
                : candidates.subList(from, to);

        // 把这次返回的菜谱 ID 记到 Redis，下次换一批自动排除
        if (!pageRecords.isEmpty()) {
            List<Long> returnedIds = pageRecords.stream().map(CookRecipes::getId).toList();
            seenIds.addAll(returnedIds);
            redisService.setCacheSet("recommended:seen:" + userId, seenIds);
        }

        Map<String, String> categoryNameMap = loadCategoryNameMap();
        Map<String, String> categoryColorMap = loadCategoryColorMap();
        Map<String, String> categoryIconMap = loadCategoryIconMap();

        // ========== 7. 组装 VO ==========
        // 合并 cook_recipes + cook_recipe_versions + categories 三表数据
        List<CookRecipeRecommendedVO> voList = pageRecords.stream().map(r -> {
            CookRecipeRecommendedVO vo = CookRecipeMapping.INSTANCE.recipeToRecommendedVO(r);
            vo.setCategoryName(r.getCategoryCode() != null ? categoryNameMap.get(r.getCategoryCode()) : "未分类");
            vo.setCategoryColor(categoryColorMap.get(r.getCategoryCode()));
            vo.setCategoryIcon(categoryIconMap.get(r.getCategoryCode()));
            CookRecipeVersions v = versionMap.get(r.getId());
            if (v != null) {
                vo.setTitle(v.getTitle());
                vo.setCoverUrl(resolveCoverUrl(v.getCoverMediaId()));
                vo.setDifficulty(v.getDifficulty());
                vo.setDifficultyName(DIFFICULTY_NAMES.getOrDefault(v.getDifficulty(), v.getDifficulty()));
                vo.setCookTime(v.getCookTime());
            }
            return vo;
        }).toList();

        Page<CookRecipeRecommendedVO> resultPage = new Page<>(pageNum, pageSize, candidates.size());

        // 标记当前用户是否已点赞该菜谱
        if (!voList.isEmpty()) {
            List<Long> ids = voList.stream().map(CookRecipeRecommendedVO::getId).toList();
            Set<Long> likedIds = queryUserInteractions(userId, "recipe", "like", ids);
            for (CookRecipeRecommendedVO vo : voList) {
                vo.setIsLiked(likedIds.contains(vo.getId()));
            }
        }

        resultPage.setRecords(voList);
        return resultPage;
    }

    /**
     * 解析逗号分隔的排除 ID 字符串
     */
    private Set<Long> parseExcludeIds(String excludeIds) {
        if (!StringUtils.hasText(excludeIds)) return Collections.emptySet();
        return Arrays.stream(excludeIds.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .map(Long::parseLong)
                .collect(Collectors.toSet());
    }

    /**
     * 解析烹饪时间字符串为分钟数，"30分钟" → 30，"55分钟" → 55。
     */
    private int parseCookTimeMinutes(String cookTime) {
        if (cookTime == null) return 0;
        String num = cookTime.replaceAll("[^0-9]", "");
        if (num.isEmpty()) return 0;
        try { return Integer.parseInt(num); } catch (NumberFormatException e) { return 0; }
    }

    // 综合评分：分类分级 +3/+2/+1, 难度匹配 +1, 烹饪时间相近度 0~1
    private double scoreRecipe(CookRecipes recipe, CookRecipeVersions version,
                               Map<String, Integer> categoryScores, String preferredDiff, int avgCookMin) {
        double score = 0;
        if (categoryScores != null && recipe.getCategoryCode() != null) {
            score += categoryScores.getOrDefault(recipe.getCategoryCode(), 0);
        }
        if (preferredDiff != null && version != null && preferredDiff.equals(version.getDifficulty())) {
            score += 1;
        }
        if (avgCookMin > 0 && version != null) {
            int cookMin = parseCookTimeMinutes(version.getCookTime());
            if (cookMin > 0) {
                score += Math.max(0, 1.0 - (double) Math.abs(cookMin - avgCookMin) / Math.max(avgCookMin, 30));
            }
        }
        return score;
    }

    // 统计用户点赞/收藏菜谱的分类频次 + 关注作者发布菜谱的分类频次
    // 返回分类→分数的 map：前 2 名 +3，3~5 名 +2，6~10 名 +1
    private Map<String, Integer> buildCategoryScores(Set<Long> interactedIds, Set<Long> followedUserIds) {
        Map<String, Long> freq = new HashMap<>();

        if (!interactedIds.isEmpty()) {
            baseMapper.selectList(new LambdaQueryWrapper<CookRecipes>().
                    in(CookRecipes::getId, interactedIds)).forEach(r -> {
                if (r.getCategoryCode() != null) freq.merge(r.getCategoryCode(), 1L, Long::sum);
            });
        }
        if (!followedUserIds.isEmpty()) {
            baseMapper.selectList(new LambdaQueryWrapper<CookRecipes>()
                    .in(CookRecipes::getAuthorId, followedUserIds)
                    .isNull(CookRecipes::getDeletedAt)
                    .eq(CookRecipes::getPublishStatus, "online")
                    .eq(CookRecipes::getReviewStatus, "published")
            ).forEach(r -> {
                if (r.getCategoryCode() != null) freq.merge(r.getCategoryCode(), 1L, Long::sum);
            });
        }

        List<Map.Entry<String, Long>> sorted = freq.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .toList();
        Map<String, Integer> scores = new LinkedHashMap<>();
        for (int i = 0; i < sorted.size() && i < 10; i++) {
            String code = sorted.get(i).getKey();
            if (i < 2)       scores.put(code, 3);
            else if (i < 5)  scores.put(code, 2);
            else             scores.put(code, 1);
        }
        return scores;
    }

    // 工具方法：将用户 DTO 内容更新到版本实体
    private void applyDtoToVersion(CookRecipeVersions v, CookRecipeUserDTO dto) {
        CookRecipeMapping.INSTANCE.updateVersionFromDto(dto, v);
    }

    // ========== 私有辅助 ==========

    // 批量查菜谱版本，对同菜谱多版本只保留最新一条
    private Map<Long, CookRecipeVersions> batchLoadVersions(List<Long> recipeIds) {
        if (recipeIds.isEmpty()) return Map.of();
        List<CookRecipeVersions> list = cookRecipeVersionsMapper.selectList(
                new LambdaQueryWrapper<CookRecipeVersions>()
                        .select(CookRecipeVersions::getRecipeId, CookRecipeVersions::getId,
                                CookRecipeVersions::getTitle, CookRecipeVersions::getCoverMediaId,
                                CookRecipeVersions::getDifficulty, CookRecipeVersions::getCookTime,
                                CookRecipeVersions::getRejectReason, CookRecipeVersions::getSupplementaryNote,
                                CookRecipeVersions::getIntro,
                                CookRecipeVersions::getStepsJson, CookRecipeVersions::getVideoJson)
                        .in(CookRecipeVersions::getRecipeId, recipeIds)
                        .orderByDesc(CookRecipeVersions::getVersionNo));
        // 用 merge 保留 id 最大的版本
        Map<Long, CookRecipeVersions> map = new LinkedHashMap<>();
        list.forEach(v -> {
            if (v.getRecipeId() != null) {
                map.merge(v.getRecipeId(), v, (a, b) -> a.getId() > b.getId() ? a : b);
            }
        });
        return map;
    }

    // 加载全部分类 code → name 映射，供 VO 组装用
    private Map<String, String> loadCategoryNameMap() {
        return cookCategoriesService.lambdaQuery()
                .isNull(CookCategories::getDeletedAt)
                .list()
                .stream()
                .collect(Collectors.toMap(CookCategories::getCategoryCode, CookCategories::getName,
                        (a, b) -> a));
    }

    // 加载全部分类 code → color 映射
    private Map<String, String> loadCategoryColorMap() {
        return cookCategoriesService.lambdaQuery()
                .isNull(CookCategories::getDeletedAt)
                .list()
                .stream()
                .filter(c -> c.getColor() != null)
                .collect(Collectors.toMap(CookCategories::getCategoryCode, CookCategories::getColor,
                        (a, b) -> a));
    }

    // 加载全部分类 code → icon 映射
    private Map<String, String> loadCategoryIconMap() {
        return cookCategoriesService.lambdaQuery()
                .isNull(CookCategories::getDeletedAt)
                .list()
                .stream()
                .filter(c -> c.getIcon() != null)
                .collect(Collectors.toMap(CookCategories::getCategoryCode, CookCategories::getIcon,
                        (a, b) -> a));
    }

    // 根据媒体 id 查出 URL（封面图）
    private String resolveCoverUrl(Long coverMediaId) {
        if (coverMediaId == null) return null;
        com.ruoyi.cook.operation.domain.MediaAsset media = operationMapper.selectMediaById(coverMediaId);
        return media != null ? media.getUrl() : null;
    }

    // 批量解析步骤图片 mediaId → imageUrl
    private void resolveStepImages(List<Step> steps) {
        if (steps == null || steps.isEmpty()) return;
        List<Long> mediaIds = steps.stream()
                .map(Step::getMediaId)
                .filter(Objects::nonNull)
                .distinct().toList();
        if (mediaIds.isEmpty()) return;
        Map<Long, String> urlMap = operationMapper.selectMediaByIds(mediaIds).stream()
                .collect(Collectors.toMap(MediaAsset::getId, MediaAsset::getUrl, (a, b) -> a));
        for (Step step : steps) {
            if (step.getMediaId() != null) {
                step.setImageUrl(urlMap.get(step.getMediaId()));
            }
        }
    }

    // 批量查用户信息
    // 校验步骤：列表不能为空，每个 step 必须有 content 或 mediaId
    private void validateSteps(List<Step> steps) {
        if (steps == null || steps.isEmpty()) {
            throw new ServiceException("图文步骤不能为空");
        }
        for (int i = 0; i < steps.size(); i++) {
            Step s = steps.get(i);
            boolean hasContent = s.getContent() != null && !s.getContent().isBlank();
            boolean hasMedia = s.getMediaId() != null;
            if (!hasContent && !hasMedia) {
                throw new ServiceException("第" + (i + 1) + "步内容不能为空");
            }
        }
    }

    private Map<Long, CookUsers> batchLoadAuthorNames(List<Long> authorIds) {
        if (authorIds.isEmpty()) return Map.of();
        return cookUsersMapper.selectBatchIds(authorIds).stream()
                .collect(Collectors.toMap(CookUsers::getId, Function.identity(), (a, b) -> a, LinkedHashMap::new));
    }

    // 填充作者昵称/头像，cook_users 查不到时回退 sys_user
    private void resolveAuthor(Long authorId,
                                java.util.function.Consumer<String> nameSetter,
                                java.util.function.Consumer<String> avatarSetter) {
        if (authorId == null) return;
        CookUsers cu = cookUsersMapper.selectById(authorId);
        if (cu != null) {
            nameSetter.accept(cu.getNickname());
            avatarSetter.accept(cu.getAvatarUrl());
            return;
        }
        // fallback：管理端创建的菜谱 authorId 可能是 sys_user.user_id
        String sysName = sysUserMapper.selectNickNameById(authorId);
        if (sysName != null) {
            nameSetter.accept(sysName);
        }
    }

    // ========== 互动 ==========
    // 点赞/收藏共用 toggleInteraction：
    //   actionType="like"/"favorite" 区分业务
    //   active=true → 执行点赞/收藏（幂等：已有 active 记录则跳过）
    //   active=false → 取消（status 置 inactive）

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void likeRecipe(Long id) {
        toggleInteraction(id, "like", true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unlikeRecipe(Long id) {
        toggleInteraction(id, "like", false);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void favoriteRecipe(Long id) {
        toggleInteraction(id, "favorite", true);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unfavoriteRecipe(Long id) {
        toggleInteraction(id, "favorite", false);
    }

    // 核心：统一处理点赞/收藏的开关逻辑
    // 唯一索引 + DuplicateKeyException 防并发，替代 select→insert 模式
    private void toggleInteraction(Long recipeId, String actionType, boolean active) {
        Long userId = requireUserId();

        // 确保菜谱存在且未删除
        CookRecipes recipe = baseMapper.selectById(recipeId);
        if (recipe == null || recipe.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }

        if (active) {
            try {
                CookContentInteractions record = new CookContentInteractions();
                record.setUserId(userId);
                record.setTargetId(recipeId);
                record.setTargetType("recipe");
                record.setActionType(actionType);
                record.setStatus("active");
                record.setCreatedAt(new Date());
                record.setUpdatedAt(new Date());
                cookContentInteractionsMapper.insert(record);
                incrementCount(recipeId, actionType, 1);
            } catch (DuplicateKeyException e) {
                // 已存在记录，从 inactive 恢复 active
                boolean reactivated = cookContentInteractionsMapper.update(null,
                        new LambdaUpdateWrapper<CookContentInteractions>()
                                .eq(CookContentInteractions::getUserId, userId)
                                .eq(CookContentInteractions::getTargetId, recipeId)
                                .eq(CookContentInteractions::getTargetType, "recipe")
                                .eq(CookContentInteractions::getActionType, actionType)
                                .eq(CookContentInteractions::getStatus, "inactive")
                                .set(CookContentInteractions::getStatus, "active")
                                .set(CookContentInteractions::getUpdatedAt, new Date())) > 0;
                if (reactivated) {
                    incrementCount(recipeId, actionType, 1);
                }
            }
        } else {
            // 取消点赞/收藏：原子更新，仅当 status=active 时才减计数
            boolean deactivated = cookContentInteractionsMapper.update(null,
                    new LambdaUpdateWrapper<CookContentInteractions>()
                            .eq(CookContentInteractions::getUserId, userId)
                            .eq(CookContentInteractions::getTargetId, recipeId)
                            .eq(CookContentInteractions::getTargetType, "recipe")
                            .eq(CookContentInteractions::getActionType, actionType)
                            .eq(CookContentInteractions::getStatus, "active")
                            .set(CookContentInteractions::getStatus, "inactive")
                            .set(CookContentInteractions::getUpdatedAt, new Date())) > 0;
            if (deactivated) {
                incrementCount(recipeId, actionType, -1);
            }
        }
    }

    // 更新菜谱主表的 like_count / favorite_count，用 GREATEST 防止负数
    private void incrementCount(Long recipeId, String actionType, int delta) {
        if ("like".equals(actionType)) {
            baseMapper.update(null, new LambdaUpdateWrapper<CookRecipes>()
                    .eq(CookRecipes::getId, recipeId)
                    .setSql("like_count = GREATEST(COALESCE(like_count, 0) + " + delta + ", 0)"));
        } else if ("favorite".equals(actionType)) {
            baseMapper.update(null, new LambdaUpdateWrapper<CookRecipes>()
                    .eq(CookRecipes::getId, recipeId)
                    .setSql("favorite_count = GREATEST(COALESCE(favorite_count, 0) + " + delta + ", 0)"));
        }
    }

    private Long requireUserId() {
        return CookSecurityHelper.requireUserId();
    }

    /**
     * 分享菜谱给互关用户或群聊，走即时消息
     */
    @Override
    public void shareRecipe(Long recipeId, String targetType, Long targetId, String text)
    {
        Long userId = requireUserId();
        if (targetType == null || targetId == null) {
            throw new ServiceException("目标类型和目标ID不能为空");
        }

        // 验证菜谱存在
        CookRecipes recipe = baseMapper.selectById(recipeId);
        if (recipe == null || recipe.getDeletedAt() != null) {
            throw new ServiceException("菜谱不存在");
        }

        if ("user".equals(targetType)) {
            shareRecipeToUser(userId, recipeId, targetId, text);
        } else if ("group".equals(targetType)) {
            shareRecipeToGroup(userId, recipeId, targetId, text);
        } else {
            throw new ServiceException("不支持的目标类型，仅支持 user/group");
        }
    }

    /**
     * 分享菜谱给互关用户：创建/获取单聊会话 → 发送分享消息 → WebSocket 实时推送
     */
    private void shareRecipeToUser(Long userId, Long recipeId, Long targetUserId, String text)
    {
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
        // 发送菜谱分享消息
        ChatMessageVo msg = chatService.sendRecipeShareMessage(userId, conv.getId(), recipeId, text);
        // WebSocket 推送
        try {
            chatWebSocketHandler.pushToUsers(
                    chatService.listConversationMemberUserIds(conv.getId()), "message", msg);
        } catch (Exception ignored) {}
    }

    /**
     * 分享菜谱给群聊：校验群成员身份 → 发送群分享消息 → WebSocket 实时推送给所有群成员
     */
    private void shareRecipeToGroup(Long userId, Long recipeId, Long groupId, String text)
    {
        chatService.listGroupMemberUserIds(groupId);

        GroupChatMessageVo msg = chatService.sendGroupRecipeShareMessage(userId, groupId, recipeId, text);
        try {
            chatWebSocketHandler.pushToUsers(
                    chatService.listGroupMemberUserIds(groupId), "group_message", msg);
        } catch (Exception ignored) {}
    }
}
