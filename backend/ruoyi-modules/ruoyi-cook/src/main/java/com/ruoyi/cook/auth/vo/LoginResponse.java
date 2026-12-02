
package com.ruoyi.cook.auth.vo;

import lombok.Data;

@Data
public class LoginResponse {
    private String userId;
    private String phone;
    private String nickname;
    private String accessToken;
    private String refreshToken;
    private Long expiresIn;
}
