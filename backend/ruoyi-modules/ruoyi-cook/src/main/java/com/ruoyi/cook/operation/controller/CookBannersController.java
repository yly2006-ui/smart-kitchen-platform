package com.ruoyi.cook.operation.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.cook.operation.domain.dto.CookBannerAddDTO;
import com.ruoyi.cook.operation.domain.dto.CookBannerUpdateDTO;
import com.ruoyi.cook.operation.service.ICookBannersService;
import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;

@Tag(name = "轮播图管理")
@Validated
@RestController
@RequestMapping("/api/admin/v1/banners")
public class CookBannersController
{
    @Autowired
    private ICookBannersService cookBannersService;

    @Operation(summary = "新增轮播图", description = "最多8张，sortNo冲突时自动后移")
    @PostMapping
    public R add(@Valid @RequestBody CookBannerAddDTO add)
    {
        cookBannersService.add(add);
        return R.ok();
    }

    @Operation(summary = "修改轮播图", description = "仅传入需要修改的字段，null字段不覆盖")
    @PutMapping
    public R update(@Valid @RequestBody CookBannerUpdateDTO update)
    {
        cookBannersService.update(update);
        return R.ok();
    }

    @Operation(summary = "查询轮播图列表", description = "按sortNo升序，自动解析图片URL")
    @GetMapping
    public R list()
    {
        return R.ok(cookBannersService.listVOs());
    }

    @Operation(summary = "查询轮播图详情", description = "返回VO，包含已解析的图片URL")
    @GetMapping("/{id}")
    public R get(@Parameter(description = "轮播图ID") @PathVariable Long id)
    {
        return R.ok(cookBannersService.getDetail(id));
    }

    @Operation(summary = "删除轮播图", description = "逻辑删除，deletedAt写入当前时间")
    @DeleteMapping("/{id}")
    public R delete(@Parameter(description = "轮播图ID") @PathVariable Long id)
    {
        cookBannersService.softDelete(id);
        return R.ok();
    }

    @Operation(summary = "移动轮播图排序", description = "direction=up上移，direction=down下移，与相邻轮播图交换sortNo")
    @PutMapping("/{id}/move")
    public R move(@Parameter(description = "轮播图ID") @PathVariable Long id,
                  @Parameter(description = "移动方向：up-上移，down-下移") @RequestParam String direction)
    {
        cookBannersService.move(id, direction);
        return R.ok();
    }

    @Operation(summary = "上架/下架轮播图", description = "status=offline下架，status=online上架")
    @PutMapping("/{id}/status")
    public R toggleStatus(@Parameter(description = "轮播图ID") @PathVariable Long id,
                          @Parameter(description = "状态：offline-下架，online-上架") @RequestParam String status)
    {
        cookBannersService.toggleStatus(id, status);
        return R.ok();
    }
}
