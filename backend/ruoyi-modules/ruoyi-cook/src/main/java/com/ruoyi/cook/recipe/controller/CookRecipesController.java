package com.ruoyi.cook.recipe.controller;
/**
 * 菜谱（用户端）控制器
 */

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresLogin;
import com.ruoyi.cook.community.dto.SharePostRequest;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeUserDTO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeAdminDetailVO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeInteractionVO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeRecommendedVO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeUserListVO;
import com.ruoyi.cook.recipe.service.ICookRecipesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@Tag(name = "菜谱管理（用户端）")
@Validated
@RestController
@RequestMapping("/api/v1/recipes")
public class CookRecipesController {

    @Autowired
    private ICookRecipesService cookRecipesService;

    /**
     * 创建菜谱。
     * @param dto   菜谱用户提交的数据对象
     * @param action 操作类型：draft 表示草稿，submit 表示提交审核
     * @return 操作结果
     */
    @Operation(summary = "我的菜谱列表", description = "不传 reviewStatus=全部；pending=审核中；published=已通过；rejected=已驳回")
    @GetMapping
    @RequiresLogin
    public R page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "审核状态：pending=审核中，published=已通过，rejected=已驳回，不传=全部")
            @RequestParam(required = false) String reviewStatus) {
        IPage<CookRecipeUserListVO> page = cookRecipesService.pageUser(pageNum, pageSize, reviewStatus);
        return R.ok(page);
    }

    // 推荐菜谱（基于用户行为提取偏好分类，按赞数降序）
    @Operation(summary = "推荐菜谱", description = "基于点赞/收藏/关注行为提取偏好分类，按赞数降序推荐")
    @GetMapping("/recommended")
    @RequiresLogin
    public R recommended(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") Integer pageSize,
            @Parameter(description = "排除的菜谱ID，逗号分隔，用于换一批") @RequestParam(required = false) String excludeIds) {
        return R.ok(cookRecipesService.pageRecommended(pageNum, pageSize, excludeIds));
    }

    // 菜谱详情（用户端，作者可看全部，非作者只能看已发布上架的）
    @Operation(summary = "菜谱详情")
    @GetMapping("/{id}")
    public R detail(@Parameter(description = "菜谱ID") @PathVariable Long id) {
        CookRecipeAdminDetailVO vo = cookRecipesService.getUserDetail(id);
        return R.ok(vo);
    }

    // 新增菜谱（用户端），action=submit 提交审核 / draft 存草稿
    @Operation(summary = "新增菜谱", description = "action=draft-草稿 submit-提交审核")
    @PostMapping
    @RequiresLogin
    public R create(@Valid @RequestBody CookRecipeUserDTO dto,
                    @RequestParam(defaultValue = "submit") String action) {
        cookRecipesService.create(dto, action);
        return R.ok();
    }

    // 更新菜谱（用户端），action=submit 提交审核 / draft 存草稿
    @Operation(summary = "更新菜谱 action=draft-草稿 submit-提交审核")
    @PutMapping("/{id}")
    @RequiresLogin
    public R update(@Parameter(description = "菜谱ID") @PathVariable Long id,
                    @Valid @RequestBody CookRecipeUserDTO dto,
                    @Parameter(description = "draft-草稿 submit-提交审核")
                    @RequestParam(defaultValue = "submit") String action) {
        cookRecipesService.updateUser(id, dto, action);
        return R.ok();
    }

    @Operation(summary = "撤回提交", description = "审核中的菜谱撤回为草稿状态")
    @PutMapping("/{id}/withdraw")
    @RequiresLogin
    public R withdraw(@Parameter(description = "菜谱ID") @PathVariable Long id) {
        cookRecipesService.withdrawReview(id);
        return R.ok();
    }

    // 删除菜谱（用户端，软删除）
    @Operation(summary = "删除菜谱（软删除）")
    @DeleteMapping("/{id}")
    @RequiresLogin
    public R delete(@Parameter(description = "菜谱ID") @PathVariable Long id) {
        cookRecipesService.deleteUser(id);
        return R.ok();
    }

    // ========== 互动（点赞/收藏） ==========

    // 点赞菜谱（幂等）
    @Operation(summary = "点赞菜谱")
    @PostMapping("/{id}/like")
    @RequiresLogin
    public R like(@Parameter(description = "菜谱ID") @PathVariable Long id) {
        cookRecipesService.likeRecipe(id);
        return R.ok();
    }

    // 取消点赞
    @Operation(summary = "取消点赞")
    @DeleteMapping("/{id}/like")
    @RequiresLogin
    public R unlike(@Parameter(description = "菜谱ID") @PathVariable Long id) {
        cookRecipesService.unlikeRecipe(id);
        return R.ok();
    }

    // 收藏菜谱（幂等）
    @Operation(summary = "收藏菜谱")
    @PostMapping("/{id}/favorite")
    @RequiresLogin
    public R favorite(@Parameter(description = "菜谱ID") @PathVariable Long id) {
        cookRecipesService.favoriteRecipe(id);
        return R.ok();
    }

    // 取消收藏
    @Operation(summary = "取消收藏")
    @DeleteMapping("/{id}/favorite")
    @RequiresLogin
    public R unfavorite(@Parameter(description = "菜谱ID") @PathVariable Long id) {
        cookRecipesService.unfavoriteRecipe(id);
        return R.ok();
    }

    @Operation(summary = "分享菜谱", description = "分享给互关用户(user)或群聊(group)，走即时消息")
    @PostMapping("/{id}/share")
    @RequiresLogin
    public R share(@Parameter(description = "菜谱ID") @PathVariable Long id,
                   @RequestBody SharePostRequest request) {
        cookRecipesService.shareRecipe(id, request.getTargetType(), request.getTargetId(), request.getText());
        return R.ok();
    }
}
