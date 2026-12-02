package com.ruoyi.cook.recipe.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.cook.recipe.domain.CookCategories;
import com.ruoyi.cook.recipe.domain.CookRecipes;
import com.ruoyi.cook.recipe.domain.vo.AdminCategoryVO;
import com.ruoyi.cook.recipe.mapper.CookRecipesMapper;
import com.ruoyi.cook.recipe.service.ICookCategoriesService;
import com.ruoyi.cook.recipe.mapping.CookCategoryMapping;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

// 管理端分类 CRUD：自动排序 + 删除校验分类下是否有菜谱
@Tag(name = "菜谱分类管理（管理端）")
@Validated
@RestController
@RequestMapping("/api/admin/v1/categories")
public class CookAdminCategoriesController {

    @Autowired
    private ICookCategoriesService cookCategoriesService;

    @Autowired
    private CookRecipesMapper cookRecipesMapper;

    // 查全部分类列表（含各分类下菜谱数），按 sortNo 升序
    @Operation(summary = "分类列表")
    @GetMapping
    @RequiresPermissions("cook:category:list")
    public R list() {
        Map<String, Long> countMap = cookRecipesMapper.selectMaps(new QueryWrapper<CookRecipes>()
                        .select("category_code, COUNT(*) as recipe_count")
                        .isNotNull("category_code")
                        .isNull("deleted_at")
                        .groupBy("category_code"))
                .stream()
                .collect(Collectors.toMap(
                        row -> (String) row.get("category_code"),
                        row -> (Long) row.get("recipe_count")
                ));

        List<AdminCategoryVO> list = cookCategoriesService.lambdaQuery()
                .isNull(CookCategories::getDeletedAt)
                .orderByAsc(CookCategories::getSortNo)
                .list()
                .stream()
                .map(e -> {
                    AdminCategoryVO vo = CookCategoryMapping.INSTANCE.toVO(e);
                    vo.setRecipeCount(countMap.getOrDefault(e.getCategoryCode(), 0L));
                    return vo;
                })
                .toList();
        return R.ok(list);
    }

    // 分类详情
    @Operation(summary = "分类详情")
    @GetMapping("/{id}")
    @RequiresPermissions("cook:category:query")
    public R get(@Parameter(description = "分类ID") @PathVariable Long id) {
        CookCategories e = cookCategoriesService.lambdaQuery()
                .eq(CookCategories::getId, id)
                .isNull(CookCategories::getDeletedAt)
                .one();
        if (e == null) {
            return R.fail("分类不存在");
        }
        AdminCategoryVO vo = CookCategoryMapping.INSTANCE.toVO(e);
        return R.ok(vo);
    }

    // 新增分类（编码唯一性校验 + 自动排序）
    @Operation(summary = "新增分类")
    @PostMapping
    @Transactional(rollbackFor = Exception.class)
    @RequiresPermissions("cook:category:add")
    public R add(@Valid @RequestBody CookCategories categories) {
        boolean exists = cookCategoriesService.lambdaQuery()
                .eq(CookCategories::getCategoryCode, categories.getCategoryCode())
                .isNull(CookCategories::getDeletedAt)
                .exists();
        if (exists) {
            return R.fail("分类编码已存在");
        }
        if (categories.getSortNo() == null) {
            Integer maxSort = cookCategoriesService.lambdaQuery()
                    .orderByDesc(CookCategories::getSortNo)
                    .last("LIMIT 1")
                    .oneOpt()
                    .map(CookCategories::getSortNo)
                    .orElse(0);
            categories.setSortNo(maxSort + 1);
        } else {
            cookCategoriesService.lambdaUpdate()
                    .ge(CookCategories::getSortNo, categories.getSortNo())
                    .isNull(CookCategories::getDeletedAt)
                    .setSql("sort_no = sort_no + 1")
                    .update();
        }
        categories.setCreatedAt(new Date());
        cookCategoriesService.save(categories);
        return R.ok();
    }

    // 编辑分类（排序变更时自动调整其他分类 sortNo）
    @Operation(summary = "编辑分类")
    @PutMapping("/{id}")
    @Transactional(rollbackFor = Exception.class)
    @RequiresPermissions("cook:category:edit")
    public R update(@Parameter(description = "分类ID") @PathVariable Long id,
                    @Valid @RequestBody CookCategories categories) {
        CookCategories exist = cookCategoriesService.lambdaQuery()
                .eq(CookCategories::getId, id)
                .isNull(CookCategories::getDeletedAt)
                .one();
        if (exist == null) {
            return R.fail("分类不存在");
        }
        categories.setCategoryCode(null); // 编码创建后不可修改，避免菜谱表关联断裂
        if (categories.getSortNo() != null && !exist.getSortNo().equals(categories.getSortNo())) {
            cookCategoriesService.lambdaUpdate()
                    .ge(CookCategories::getSortNo, categories.getSortNo())
                    .ne(CookCategories::getId, id)
                    .isNull(CookCategories::getDeletedAt)
                    .setSql("sort_no = sort_no + 1")
                    .update();
        }
        categories.setId(id);
        categories.setUpdatedAt(new Date());
        cookCategoriesService.updateById(categories);
        return R.ok();
    }

    // 删除分类（该分类下的菜谱设为未分类）
    @Operation(summary = "删除分类")
    @DeleteMapping("/{id}")
    @Transactional(rollbackFor = Exception.class)
    @RequiresPermissions("cook:category:remove")
    public R delete(@Parameter(description = "分类ID") @PathVariable Long id) {
        CookCategories exist = cookCategoriesService.lambdaQuery()
                .eq(CookCategories::getId, id)
                .isNull(CookCategories::getDeletedAt)
                .one();
        if (exist == null) {
            return R.fail("分类不存在");
        }
        // 该分类下的菜谱设为未分类
        cookRecipesMapper.update(null, new LambdaUpdateWrapper<CookRecipes>()
                .eq(CookRecipes::getCategoryCode, exist.getCategoryCode())
                .isNull(CookRecipes::getDeletedAt)
                .set(CookRecipes::getCategoryCode, null));
        exist.setDeletedAt(new Date());
        cookCategoriesService.updateById(exist);
        return R.ok();
    }
}
