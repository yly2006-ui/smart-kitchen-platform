package com.ruoyi.cook.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * Knife4j 调试验证接口
 *
 * @author ruoyi
 */
@Tag(name = "Knife4j调试验证")
@RestController
@RequestMapping("/cook/knife4j")
public class Knife4jDebugController
{
    @Operation(summary = "连通性测试")
    @GetMapping("/ping")
    public AjaxResult ping()
    {
        return AjaxResult.success("pong");
    }
}
