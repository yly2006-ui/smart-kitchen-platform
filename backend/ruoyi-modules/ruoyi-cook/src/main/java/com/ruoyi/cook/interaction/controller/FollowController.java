package com.ruoyi.cook.interaction.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresLogin;
import com.ruoyi.cook.interaction.service.IFollowService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 关注管理控制器
 * 提供关注/取消关注、关注列表查询、关注状态检查接口
 */
@Tag(name = "关注管理")
@Validated
@RestController
@RequestMapping("/api/v1/follow")
@RequiresLogin
public class FollowController {

    @Autowired
    private IFollowService followService;

    /**
     * 关注指定用户
     */
    @Operation(summary = "关注用户")
    @PostMapping("/{targetUserId}")
    public R follow(@Parameter(description = "被关注用户ID") @PathVariable Long targetUserId) {
        followService.follow(targetUserId);
        return R.ok();
    }

    /**
     * 取消关注指定用户
     */
    @Operation(summary = "取消关注")
    @DeleteMapping("/{targetUserId}")
    public R unfollow(@Parameter(description = "被关注用户ID") @PathVariable Long targetUserId) {
        followService.unfollow(targetUserId);
        return R.ok();
    }

    /**
     * 获取当前登录用户的关注列表
     */
    @Operation(summary = "我的关注列表")
    @GetMapping("/following")
    public R following() {
        return R.ok(followService.listFollowing());
    }

    /**
     * 获取当前登录用户的互相关注列表
     */
    @Operation(summary = "互相关注列表")
    @GetMapping("/mutual")
    public R mutual() {
        return R.ok(followService.listMutualFollowing());
    }

    /**
     * 检查当前用户是否已关注指定用户
     */
    @Operation(summary = "是否已关注")
    @GetMapping("/{targetUserId}/check")
    public R check(@Parameter(description = "被关注用户ID") @PathVariable Long targetUserId) {
        boolean following = followService.isFollowing(targetUserId);
        return R.ok(Map.of("following", following));
    }
}
