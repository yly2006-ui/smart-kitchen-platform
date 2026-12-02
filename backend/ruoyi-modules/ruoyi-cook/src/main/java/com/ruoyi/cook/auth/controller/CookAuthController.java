
package com.ruoyi.cook.auth.controller;

import com.ruoyi.cook.auth.dto.LoginRequest;
import com.ruoyi.cook.auth.dto.RegisterRequest;
import com.ruoyi.cook.auth.dto.ResetPasswordRequest;
import com.ruoyi.cook.auth.dto.SendCodeRequest;
import com.ruoyi.cook.auth.service.ICookAuthService;
import com.ruoyi.cook.auth.vo.LoginResponse;
import com.ruoyi.cook.auth.vo.SendCodeResponse;
import com.ruoyi.cook.auth.vo.UserInfoVO;
import com.ruoyi.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Tag(name = "用户认证", description = "用户登录、注册、验证码等接口")
public class CookAuthController {

    private final ICookAuthService cookAuthService;

    @Operation(summary = "发送验证码", description = "根据手机号和场景发送验证码，验证码有效期5分钟")
    @PostMapping("/codes")
    public R<SendCodeResponse> sendCode(@Valid @RequestBody SendCodeRequest request) {
        SendCodeResponse response = cookAuthService.sendCode(request.getPhone(), request.getScene());
        return R.ok(response);
    }

    @Operation(summary = "用户登录", description = "支持验证码登录和密码登录两种方式")
    @PostMapping("/login")
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = cookAuthService.login(request);
        return R.ok(response);
    }

    @Operation(summary = "用户注册", description = "使用验证码进行注册，创建新用户")
    @PostMapping("/register")
    public R<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        LoginResponse response = cookAuthService.register(request);
        return R.ok(response);
    }

    @Operation(summary = "重置密码", description = "使用验证码重置密码")
    @PostMapping("/password/reset")
    public R<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        cookAuthService.resetPassword(request.getPhone(), request.getCode(), 
                                      request.getPassword(), request.getConfirmPassword());
        return R.ok();
    }

    @Operation(summary = "获取用户信息", description = "根据用户ID获取用户基本信息")
    @GetMapping("/user-info")
    public R<UserInfoVO> getUserInfo(@RequestParam Long userId) {
        UserInfoVO userInfo = cookAuthService.getUserInfo(userId);
        return R.ok(userInfo);
    }

    @Operation(summary = "用户登出", description = "清除用户登录状态")
    @PostMapping("/logout")
    public R<Void> logout() {
        cookAuthService.logout();
        return R.ok();
    }
}
