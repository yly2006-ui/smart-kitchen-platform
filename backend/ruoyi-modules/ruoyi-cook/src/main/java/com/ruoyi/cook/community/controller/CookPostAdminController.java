package com.ruoyi.cook.community.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.cook.community.dto.PostAuditRequest;
import com.ruoyi.cook.community.service.ICookPostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理端-动态管理（举报模块专用）
 */
@Tag(name = "动态管理（管理端）")
@RestController
@RequestMapping("/api/admin/v1/posts")
public class CookPostAdminController {

    @Autowired
    private ICookPostService cookPostService;

    @Operation(summary = "屏蔽动态（举报模块专用）", description = "将动态设为 rejected 状态，不走审核流程")
    @PostMapping("/{id}/block")
    @RequiresPermissions("cook:report:edit")
    public R blockPost(@Parameter(description = "动态ID") @PathVariable Long id,
                       @Valid @RequestBody PostAuditRequest request) {
        cookPostService.blockPost(id, request.getReason());
        return R.ok();
    }
}
