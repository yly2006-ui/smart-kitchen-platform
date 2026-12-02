
package com.ruoyi.cook.auth.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 发送验证码响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "发送验证码响应")
public class SendCodeResponse {

    @Schema(description = "手机号")
    private String phone;

    @Schema(description = "验证码（开发测试环境返回，生产环境为空）")
    private String code;

    @Schema(description = "验证码有效期（分钟）")
    private Integer expiresIn;

    @Schema(description = "提示信息")
    private String message;
}
