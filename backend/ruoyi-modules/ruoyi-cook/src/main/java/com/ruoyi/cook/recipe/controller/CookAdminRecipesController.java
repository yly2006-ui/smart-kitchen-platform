package com.ruoyi.cook.recipe.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeAdminDTO;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeBatchDeleteDTO;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeBlockDTO;
import com.ruoyi.cook.recipe.domain.dto.CookRecipeRejectDTO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeAdminDetailVO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeAdminListVO;
import com.ruoyi.cook.recipe.domain.vo.CookRecipeReviewVO;
import com.ruoyi.cook.recipe.domain.vo.CookReviewStatsVO;
import com.ruoyi.cook.recipe.service.ICookRecipesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

// 管理端菜谱 CRUD + 审核流程
@Tag(name = "菜谱管理（管理端）")
@Validated
@RestController
@RequestMapping("/api/admin/v1/recipes")
public class CookAdminRecipesController {

    @Autowired
    private ICookRecipesService cookRecipesService;

    // 分页查询管理端菜谱列表，支持关键词/分类/难度/发布状态过滤
    @Operation(summary = "菜谱列表（分页）")
    @GetMapping
    @RequiresPermissions("cook:recipe:list")
    public R page(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "关键词（标题）") @RequestParam(required = false) String keyword,
            @Parameter(description = "分类编码") @RequestParam(required = false) String categoryCode,
            @Parameter(description = "难度：easy-简单，medium-中等，hard-困难") @RequestParam(required = false) String difficulty,
            @Parameter(description = "发布状态：offline-下架，online-已上架") @RequestParam(required = false) String publishStatus) {
        IPage<CookRecipeAdminListVO> page = cookRecipesService.pageAdmin(pageNum, pageSize, keyword, categoryCode, difficulty, publishStatus);
        return R.ok(page);
    }

    // 查询菜谱完整详情（含版本内容）
    @Operation(summary = "菜谱详情")
    @GetMapping("/{id}")
    @RequiresPermissions("cook:recipe:query")
    public R detail(@Parameter(description = "菜谱ID") @PathVariable Long id) {
        CookRecipeAdminDetailVO vo = cookRecipesService.getAdminDetail(id);
        return R.ok(vo);
    }

    // 新增菜谱（管理端直接 published + online，无需审核）
    @Operation(summary = "新增菜谱")
    @PostMapping
    @RequiresPermissions("cook:recipe:add")
    public R add(@Valid @RequestBody CookRecipeAdminDTO dto) {
        cookRecipesService.createAdmin(dto);
        return R.ok();
    }

    // 编辑菜谱（管理端直接覆盖版本内容，免审核）
    @Operation(summary = "编辑菜谱")
    @PutMapping("/{id}")
    @RequiresPermissions("cook:recipe:edit")
    public R update(@Parameter(description = "菜谱ID") @PathVariable Long id,
                    @Valid @RequestBody CookRecipeAdminDTO dto) {
        cookRecipesService.updateAdmin(id, dto);
        return R.ok();
    }

    // 删除菜谱（软删除，置 deletedAt）
    @Operation(summary = "删除菜谱（软删除）")
    @DeleteMapping("/{id}")
    @RequiresPermissions("cook:recipe:remove")
    public R delete(@Parameter(description = "菜谱ID") @PathVariable Long id) {
        cookRecipesService.deleteAdmin(id);
        return R.ok();
    }

    // 批量删除菜谱（软删除）
    @Operation(summary = "批量删除菜谱（软删除）")
    @DeleteMapping("/batch")
    @RequiresPermissions("cook:recipe:remove")
    public R deleteBatch(@Valid @RequestBody CookRecipeBatchDeleteDTO dto) {
        cookRecipesService.deleteAdminBatch(dto.getIds());
        return R.ok();
    }

    // ========== 审核 ==========

    // ========== 举报模块：菜谱下架（不走审核流程） ==========

    @Operation(summary = "菜谱下架（举报模块专用）")
    @PostMapping("/{id}/block")
    @RequiresPermissions("cook:report:edit")
    public R blockRecipe(@Parameter(description = "菜谱ID") @PathVariable Long id,
                         @Valid @RequestBody CookRecipeBlockDTO dto) {
        cookRecipesService.blockRecipe(id, dto.getReason());
        return R.ok();
    }

    // ========== 审核 ==========

    // 审核统计：待审/通过/驳回数量 + 通过率
    @Operation(summary = "审核统计数据（待审核/已通过/已驳回/通过率）")
    @GetMapping("/review/stats")
    @RequiresPermissions("cook:recipe:review")
    public R reviewStats() {
        CookReviewStatsVO stats = cookRecipesService.reviewStats();
        return R.ok(stats);
    }

    // 分页查询审核列表，支持关键词/分类/审核状态过滤
    @Operation(summary = "菜谱审核列表（分页）")
    @GetMapping("/review")
    @RequiresPermissions("cook:recipe:review")
    public R reviewPage(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "10") Integer pageSize,
            @Parameter(description = "关键词（标题）") @RequestParam(required = false) String keyword,
            @Parameter(description = "分类编码") @RequestParam(required = false) String categoryCode,
            @Parameter(description = "审核状态：pending-待审，published-通过，rejected-驳回") @RequestParam(required = false) String reviewStatus) {
        IPage<CookRecipeReviewVO> page = cookRecipesService.pageReview(pageNum, pageSize, keyword, categoryCode, reviewStatus);
        return R.ok(page);
    }

    // 审核通过 → reviewStatus=published + publishStatus=online
    @Operation(summary = "通过审核")
    @PutMapping("/{id}/review/approve")
    @RequiresPermissions("cook:recipe:review")
    public R approveReview(@Parameter(description = "菜谱ID") @PathVariable Long id) {
        cookRecipesService.approveReview(id);
        return R.ok();
    }

    // 驳回菜谱 → reviewStatus=rejected + 写入驳回原因
    @Operation(summary = "驳回菜谱")
    @PutMapping("/{id}/review/reject")
    @RequiresPermissions("cook:recipe:review")
    public R rejectReview(@Parameter(description = "菜谱ID") @PathVariable Long id,
                          @Valid @RequestBody CookRecipeRejectDTO dto) {
        cookRecipesService.rejectReview(id, dto);
        return R.ok();
    }
}
