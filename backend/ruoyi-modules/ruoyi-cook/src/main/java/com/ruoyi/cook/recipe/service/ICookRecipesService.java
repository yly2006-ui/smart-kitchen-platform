package com.ruoyi.cook.recipe.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.cook.recipe.domain.CookRecipes;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeAdminDTO;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeBlockDTO;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeRejectDTO;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeUserDTO;
import com.ruoyi.cook.recipe.domain.vo.AdminCategoryVO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeAdminDetailVO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeAdminListVO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeInteractionVO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeRecommendedVO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeReviewVO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeUserListVO;
import com.ruoyi.cook.recipe.domain.vo.CookReviewStatsVO;
import com.ruoyi.cook.recipe.domain.vo.CookCategoryVO;
import com.ruoyi.cook.recipe.domain.vo.CookCategoryGroupVO;
import java.util.List;

// 菜谱服务接口 — 管理端/审核/用户端 API
public interface ICookRecipesService extends IService<CookRecipes> {

    // 获取分类列表项
    List<CookCategoryVO> listCategoryItems();

    // 获取分类分组列表
    List<CookCategoryGroupVO> listCategoryGroups();

    // === 管理端 ===

    // 分页查询管理端菜谱列表
    IPage<CookRecipeAdminListVO> pageAdmin(Integer pageNum, Integer pageSize,
                                           String keyword, String categoryCode,
                                           String difficulty, String publishStatus);

    // 获取管理端菜谱详情
    CookRecipeAdminDetailVO getAdminDetail(Long id);

    // 新增菜谱（管理端）
    void createAdmin(CookRecipeAdminDTO dto);

    // 修改菜谱（管理端）
    void updateAdmin(Long id, CookRecipeAdminDTO dto);

    // 删除菜谱（管理端）
    void deleteAdmin(Long id);

    // 批量删除菜谱
    void deleteAdminBatch(List<Long> ids);

    // === 审核 ===

    // 审核统计
    CookReviewStatsVO reviewStats();

    // 分页查询待审核菜谱列表
    IPage<CookRecipeReviewVO> pageReview(Integer pageNum, Integer pageSize,
                                          String keyword, String categoryCode,
                                          String reviewStatus);

    // 审核通过
    void approveReview(Long id);

    // 审核驳回
    void rejectReview(Long id, CookRecipeRejectDTO dto);

    // 菜谱下架（举报模块专用，不走审核流程）
    void blockRecipe(Long id, String reason);

    // === 用户端 ===

    // 新增菜谱（用户端）
    void create(CookRecipeUserDTO dto, String action);

    // 分页查询用户菜谱列表
    IPage<CookRecipeUserListVO> pageUser(Integer pageNum, Integer pageSize, String reviewStatus);

    // 分页查询推荐菜谱
    IPage<CookRecipeRecommendedVO> pageRecommended(Integer pageNum, Integer pageSize, String excludeIds);

    // 分页查询收藏的菜谱
    IPage<CookRecipeInteractionVO> pageFavorited(Integer pageNum, Integer pageSize);

    // 分页查询已点赞的菜谱
    IPage<CookRecipeInteractionVO> pageLiked(Integer pageNum, Integer pageSize);

    // 获取用户端菜谱详情
    CookRecipeAdminDetailVO getUserDetail(Long id);

    // 修改菜谱（用户端）
    void updateUser(Long id, CookRecipeUserDTO dto, String action);

    // 撤回提交（审核中 → 草稿）
    void withdrawReview(Long id);

    // 删除菜谱（用户端）
    void deleteUser(Long id);

    // === 互动（点赞/收藏，存 cook_content_interactions 表） ===

    /** 点赞菜谱，幂等：已点赞则忽略 */
    void likeRecipe(Long id);

    /** 取消点赞，将 interaction status 置为 inactive */
    void unlikeRecipe(Long id);

    /** 收藏菜谱，幂等：已收藏则忽略 */
    void favoriteRecipe(Long id);

    /** 取消收藏，将 interaction status 置为 inactive */
    void unfavoriteRecipe(Long id);

    /** 分享菜谱给互关用户或群聊，走即时消息 */
    void shareRecipe(Long recipeId, String targetType, Long targetId, String text);
}
