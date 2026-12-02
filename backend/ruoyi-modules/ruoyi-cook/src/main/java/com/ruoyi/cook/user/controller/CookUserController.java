
package com.ruoyi.cook.user.controller;

import com.ruoyi.cook.common.security.CookSecurityHelper;
import com.ruoyi.cook.user.dto.UserInterestsRequest;
import com.ruoyi.cook.user.dto.UserUpdateRequest;
import com.ruoyi.cook.user.service.ICookUserService;
import com.ruoyi.cook.user.vo.UserProfileVO;
import com.ruoyi.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "用户管理", description = "用户资料、关注管理等接口")
public class CookUserController {

    private final ICookUserService cookUserService;

    private Long getUserId() {
        return CookSecurityHelper.requireUserId();
    }

    @Operation(summary = "获取当前用户信息", description = "获取登录用户的详细资料，用户ID从token中自动解析")
    @GetMapping("/me")
    public R<UserProfileVO> getCurrentUserInfo() {
        UserProfileVO userInfo = cookUserService.getCurrentUserInfo(getUserId());
        return R.ok(userInfo);
    }

    @Operation(summary = "更新用户资料", description = "更新当前登录用户的个人资料")
    @PutMapping("/me")
    public R<UserProfileVO> updateUserInfo(@Valid @RequestBody UserUpdateRequest updateRequest) {
        UserProfileVO userInfo = cookUserService.updateUserInfo(getUserId(), updateRequest);
        return R.ok(userInfo);
    }

    @Operation(summary = "更新兴趣标签", description = "更新用户的兴趣爱好标签")
    @PutMapping("/me/interests")
    public R<Void> updateUserInterests(@Valid @RequestBody UserInterestsRequest interestsRequest) {
        cookUserService.updateUserInterests(getUserId(), interestsRequest);
        return R.ok();
    }

    @Operation(summary = "获取用户公开资料", description = "根据用户ID获取指定用户的公开资料")
    @GetMapping("/{id}/profile")
    public R<UserProfileVO> getUserProfile(@PathVariable Long id) {
        UserProfileVO profile = cookUserService.getUserProfile(id);
        return R.ok(profile);
    }

    @Operation(summary = "获取推荐用户", description = "获取系统推荐的用户列表")
    @GetMapping("/recommended")
    public R<List<UserProfileVO>> getRecommendedUsers() {
        List<UserProfileVO> users = cookUserService.getRecommendedUsers();
        return R.ok(users);
    }

    @Operation(summary = "关注用户", description = "关注指定用户")
    @PostMapping("/{id}/follow")
    public R<Void> followUser(@PathVariable Long id) {
        cookUserService.followUser(getUserId(), id);
        return R.ok();
    }

    @Operation(summary = "取消关注", description = "取消关注指定用户")
    @DeleteMapping("/{id}/follow")
    public R<Void> unfollowUser(@PathVariable Long id) {
        cookUserService.unfollowUser(getUserId(), id);
        return R.ok();
    }
}
