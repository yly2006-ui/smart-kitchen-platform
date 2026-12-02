package com.ruoyi.cook.recipe.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.cook.recipe.domain.vo.CookCategoryGroupVO;
import com.ruoyi.cook.recipe.domain.vo.CookCategoryVO;
import com.ruoyi.cook.recipe.service.ICookRecipesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// 用户端分类查询：平铺列表 + 分组列表
@Tag(name = "菜谱分类（用户端）")
@Validated
@RestController
@RequestMapping("/api/v1/categories")
public class CookCategoriesController {

    @Autowired
    private ICookRecipesService cookRecipesService;

    // 查全部分类平铺列表（首页可截前N条）
    @Operation(summary = "全部分类列表", description = "返回全部启用分类的平铺列表；首页可自行截取前9条")
    @GetMapping
    public R list() {
        List<CookCategoryVO> list = cookRecipesService.listCategoryItems();
        return R.ok(list);
    }

    // 查全部分类并分组（按 groupCode 分组，点击更多分类页用）
    @Operation(summary = "全部分类分组列表", description = "点击更多分类使用，返回全部启用分类，并按groupCode分组")
    @GetMapping("/groups")
    public R groups() {
        List<CookCategoryGroupVO> groups = cookRecipesService.listCategoryGroups();
        return R.ok(groups);
    }
}
