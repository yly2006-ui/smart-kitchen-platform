
package com.ruoyi.cook.auth.dto;

import lombok.Data;

@Data
public class RegisterRequest {
    private String phone;
    private String code;
    private String password;
    private String confirmPassword;
    private String nickname;
}
