package com.ruoyi.cook.community.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PostAuditRequest {

    @NotBlank(message = "处理原因不能为空")
    private String reason;

    private String blockAction;
}