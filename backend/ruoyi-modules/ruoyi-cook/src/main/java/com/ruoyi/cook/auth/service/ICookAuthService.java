
package com.ruoyi.cook.auth.service;

import com.ruoyi.cook.auth.dto.LoginRequest;
import com.ruoyi.cook.auth.dto.RegisterRequest;
import com.ruoyi.cook.auth.vo.LoginResponse;
import com.ruoyi.cook.auth.vo.SendCodeResponse;
import com.ruoyi.cook.auth.vo.UserInfoVO;

public interface ICookAuthService {

    SendCodeResponse sendCode(String phone, String scene);

    LoginResponse login(LoginRequest request);

    LoginResponse register(RegisterRequest request);

    void resetPassword(String phone, String code, String password, String confirmPassword);

    UserInfoVO getUserInfo(Long userId);

    void logout();
}
