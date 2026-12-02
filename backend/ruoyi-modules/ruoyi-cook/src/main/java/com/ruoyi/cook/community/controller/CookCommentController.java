package com.ruoyi.cook.community.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresLogin;
import com.ruoyi.common.security.annotation.RequiresPermissions;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.cook.community.domain.CookPosts;
import com.ruoyi.cook.community.domain.vo.CookCommentVO;
import com.ruoyi.cook.community.dto.CommentCreateRequest;
import com.ruoyi.cook.community.mapper.CookPostsMapper;
import com.ruoyi.cook.community.service.ICookCommentService;
import com.ruoyi.cook.interaction.domain.CookComments;
import com.ruoyi.cook.interaction.mapper.CookCommentsMapper;
import jakarta.validation.Valid;
import com.ruoyi.cook.recipe.domain.CookRecipes;
import com.ruoyi.cook.recipe.mapper.CookRecipesMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 评论 Controller
 * 提供动态评论和菜谱评论的分页查询、发表、删除接口，支持回复嵌套
 */
@Tag(name = "评论")
@RestController
@RequestMapping("/api/v1")
public class CookCommentController {

    @Autowired
    private ICookCommentService cookCommentService;

    @Autowired
    private CookPostsMapper cookPostsMapper;

    @Autowired
    private CookRecipesMapper cookRecipesMapper;

    @Autowired
    private CookCommentsMapper cookCommentsMapper;

    // ===== 社区动态评论 =====

    @Operation(summary = "动态评论列表（时间倒序，回复嵌套）")
    @GetMapping("/posts/{postId}/comments")
    public R pagePostComments(
            @PathVariable Long postId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        CookPosts post = cookPostsMapper.selectById(postId);
        if (post == null) {
            return R.fail("动态不存在");
        }
        IPage<CookCommentVO> page = cookCommentService.pageComments("post", postId, pageNum, pageSize);
        // 从数据库实时统计全部评论（含回复），不走可能不同步的 comment_count 字段
        long totalComments = cookCommentsMapper.selectCount(
                new LambdaQueryWrapper<CookComments>()
                        .eq(CookComments::getTargetType, "post")
                        .eq(CookComments::getTargetId, postId)
                        .isNull(CookComments::getDeletedAt));
        return R.ok(Map.of("page", page, "totalComments", totalComments));
    }

    @Operation(summary = "发表动态评论 / 回复评论")
    @PostMapping("/posts/{postId}/comments")
    @RequiresLogin
    public R createPostComment(
            @PathVariable Long postId,
            @Valid @RequestBody CommentCreateRequest request) {
        Long commentId = cookCommentService.createComment("post", postId, request.getContent(), request.getParentId());
        return R.ok(Map.of("id", commentId));
    }

    // ===== 菜谱评论 =====

    @Operation(summary = "菜谱评论列表")
    @GetMapping("/recipes/{recipeId}/comments")
    public R pageRecipeComments(
            @PathVariable Long recipeId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        CookRecipes recipe = cookRecipesMapper.selectById(recipeId);
        if (recipe == null) {
            return R.fail("菜谱不存在");
        }
        IPage<CookCommentVO> page = cookCommentService.pageComments("recipe", recipeId, pageNum, pageSize);
        long totalComments = cookCommentsMapper.selectCount(
                new LambdaQueryWrapper<CookComments>()
                        .eq(CookComments::getTargetType, "recipe")
                        .eq(CookComments::getTargetId, recipeId)
                        .isNull(CookComments::getDeletedAt));
        return R.ok(Map.of("page", page, "totalComments", totalComments));
    }

    @Operation(summary = "发表菜谱评论 / 回复评论")
    @PostMapping("/recipes/{recipeId}/comments")
    @RequiresLogin
    public R createRecipeComment(
            @PathVariable Long recipeId,
            @Valid @RequestBody CommentCreateRequest request) {
        Long commentId = cookCommentService.createComment("recipe", recipeId, request.getContent(), request.getParentId());
        return R.ok(Map.of("id", commentId));
    }

    // ===== 评论点赞/取消点赞 =====

    @Operation(summary = "点赞评论")
    @PostMapping("/comments/{commentId}/like")
    @RequiresLogin
    public R likeComment(@PathVariable Long commentId) {
        cookCommentService.likeComment(commentId);
        return R.ok();
    }

    @Operation(summary = "取消点赞评论")
    @DeleteMapping("/comments/{commentId}/like")
    @RequiresLogin
    public R unlikeComment(@PathVariable Long commentId) {
        cookCommentService.unlikeComment(commentId);
        return R.ok();
    }

    // ===== 通用删除 =====

    @Operation(summary = "删除评论")
    @DeleteMapping("/comments/{commentId}")
    @RequiresLogin
    public R deleteComment(@PathVariable Long commentId) {
        cookCommentService.deleteComment(commentId);
        return R.ok();
    }

    // ===== 管理端标记违规 =====

    @Operation(summary = "管理端标记评论违规", description = "管理员标记违规评论为 rejected 状态")
    @RequiresPermissions("cook:report:edit")
    @DeleteMapping("/admin/comments/{commentId}")
    public R markCommentRejected(@PathVariable Long commentId) {
        CookComments comment = cookCommentsMapper.selectById(commentId);
        if (comment == null || comment.getDeletedAt() != null) {
            throw new ServiceException("评论不存在");
        }
        comment.setStatus("rejected");
        cookCommentsMapper.updateById(comment);
        return R.ok();
    }
}
