
package com.ruoyi.cook.auth.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String phone;
    private String password;
    private String code;
}
