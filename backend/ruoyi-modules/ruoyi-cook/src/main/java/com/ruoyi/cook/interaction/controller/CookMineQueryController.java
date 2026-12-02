package com.ruoyi.cook.interaction.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresLogin;
import com.ruoyi.cook.interaction.domain.vo.CookMineListVO;
import com.ruoyi.cook.interaction.service.ICookMineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "我的收藏和点赞")
@RestController
@RequestMapping("/api/v1/mine")
public class CookMineQueryController {

    @Autowired
    private ICookMineService cookMineService;

    @Operation(summary = "我的点赞列表", description = "type=recipe 查点赞菜谱，type=post 查点赞动态")
    @GetMapping("/likes")
    @RequiresLogin
    public R listLikes(
            @RequestParam
            @Parameter(description = "类型，recipe=菜谱，post=动态")
            String type) {
        CookMineListVO data = cookMineService.listLiked(type);
        return R.ok(data);
    }

    @Operation(summary = "我的收藏列表", description = "type=recipe 查收藏菜谱，type=post 查收藏动态")
    @GetMapping("/favorites")
    @RequiresLogin
    public R listFavorites(
            @RequestParam
            @Parameter(description = "类型，recipe=菜谱，post=动态")
            String type) {
        CookMineListVO data = cookMineService.listFavorited(type);
        return R.ok(data);
    }
}
