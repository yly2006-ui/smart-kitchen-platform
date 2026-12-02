package com.ruoyi.cook.operation.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.cook.operation.service.ICookBannersService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "轮播图（用户端）")
@Validated
@RestController
@RequestMapping("/api/v1/banners")
public class CookUserBannersController
{
    @Autowired
    private ICookBannersService cookBannersService;

    @Operation(summary = "用户端轮播图列表", description = "返回已上架、未删除、当前时间有效的轮播图，按sortNo升序")
    @GetMapping
    public R list()
    {
        return R.ok(cookBannersService.listEnabledVOs());
    }

    @Operation(summary = "记录曝光", description = "曝光次数 +1，前端展示时调用")
    @PostMapping("/{id}/exposure")
    public R trackExposure(@PathVariable Long id)
    {
        cookBannersService.trackExposure(id);
        return R.ok();
    }

    @Operation(summary = "记录点击", description = "点击次数 +1，用户点击轮播图时调用")
    @PostMapping("/{id}/click")
    public R trackClick(@PathVariable Long id)
    {
        cookBannersService.trackClick(id);
        return R.ok();
    }
}
