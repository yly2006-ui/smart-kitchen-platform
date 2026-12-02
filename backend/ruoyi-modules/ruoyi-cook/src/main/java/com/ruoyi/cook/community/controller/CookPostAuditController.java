package com.ruoyi.cook.community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.cook.community.dto.PostAuditRequest;
import com.ruoyi.cook.community.service.ICookPostAuditService;
import com.ruoyi.cook.community.vo.PostAuditVO;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.core.utils.StringUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/v1/post-audits")
@RequiredArgsConstructor
@Tag(name = "管理端-动态审核", description = "社区动态审核管理接口")
public class CookPostAuditController {

    private final ICookPostAuditService cookPostAuditService;

    @Operation(summary = "动态审核列表")
    @GetMapping
    public R<IPage<PostAuditVO>> pageAuditPosts(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String query,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        String queryKeyword = StringUtils.hasText(keyword) ? keyword : 
                             (StringUtils.hasText(search) ? search : query);
        return R.ok(cookPostAuditService.pageAuditPosts(status, queryKeyword, pageNum, pageSize));
    }

    @Operation(summary = "动态审核详情")
    @GetMapping("/{id}")
    public R<PostAuditVO> getAuditPostDetail(@PathVariable Long id) {
        return R.ok(cookPostAuditService.getAuditPostDetail(id));
    }

    @Operation(summary = "动态审核通过")
    @PostMapping("/{id}/approve")
    public R<Void> approvePost(@PathVariable Long id) {
        cookPostAuditService.approvePost(id);
        return R.ok();
    }

    @Operation(summary = "驳回动态", description = "驳回动态，状态变为rejected")
    @PostMapping("/{id}/block")
    public R<Void> blockPost(@PathVariable Long id, @Valid @RequestBody PostAuditRequest request) {
        cookPostAuditService.blockPost(id, request);
        return R.ok();
    }

    @Operation(summary = "恢复动态")
    @PostMapping("/{id}/restore")
    public R<Void> restorePost(@PathVariable Long id) {
        cookPostAuditService.restorePost(id);
        return R.ok();
    }
}