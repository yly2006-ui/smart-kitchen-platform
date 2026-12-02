package com.ruoyi.cook.community.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.common.core.domain.R;
import com.ruoyi.common.security.annotation.RequiresLogin;
import com.ruoyi.cook.community.domain.CookPosts;
import com.ruoyi.cook.community.domain.vo.CookPostVO;
import com.ruoyi.cook.community.domain.vo.HotTopicVO;
import com.ruoyi.cook.community.dto.CreatePostRequest;
import com.ruoyi.cook.community.dto.SharePostRequest;
import com.ruoyi.cook.community.service.ICookPostService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 社区动态 Controller
 * 提供帖子列表查询接口（全部/关注/分类过滤）
 */
@Tag(name = "社区动态")
@RestController
@RequestMapping("/api/v1/posts")
public class CookPostController {

    @Autowired
    private ICookPostService cookPostService;

    @Operation(summary = "动态列表", description = "type=空返回推荐(点赞倒序), follow=关注, checkin=打卡, 话题名称=按话题过滤")
    @GetMapping
    public R pagePosts(
            @Parameter(description = "空=推荐(最新), follow=关注, checkin=打卡, 话题名称=按话题过滤")
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize) {
        IPage<CookPostVO> page = cookPostService.pagePosts(type, pageNum, pageSize);
        return R.ok(page);
    }

    @Operation(summary = "热门话题 TOP 5", description = "统计全部已发布动态中话题标签使用次数，返回前5")
    @GetMapping("/hot-topics")
    public R<List<HotTopicVO>> hotTopics() {
        return R.ok(cookPostService.listHotTopics(5));
    }

    @Operation(summary = "动态详情", description = "返回动态完整信息，含收藏数、当前用户点赞/收藏/关注状态")
    @GetMapping("/{id}")
    public R<CookPostVO> getPostDetail(@PathVariable Long id) {
        return R.ok(cookPostService.getPostDetail(id));
    }

    @Operation(summary = "分享动态", description = "分享给互关用户(user)或群聊(group)，走即时消息")
    @PostMapping("/{id}/share")
    @RequiresLogin
    public R sharePost(@PathVariable Long id, @RequestBody SharePostRequest request) {
        cookPostService.sharePost(id, request);
        return R.ok();
    }

    @Operation(summary = "点赞帖子")
    @PostMapping("/{id}/like")
    @RequiresLogin
    public R likePost(@PathVariable Long id) {
        cookPostService.likePost(id);
        return R.ok();
    }

    @Operation(summary = "取消点赞帖子")
    @DeleteMapping("/{id}/like")
    @RequiresLogin
    public R unlikePost(@PathVariable Long id) {
        cookPostService.unlikePost(id);
        return R.ok();
    }

    @Operation(summary = "收藏帖子")
    @PostMapping("/{id}/favorite")
    @RequiresLogin
    public R favoritePost(@PathVariable Long id) {
        cookPostService.favoritePost(id);
        return R.ok();
    }

    @Operation(summary = "取消收藏帖子")
    @DeleteMapping("/{id}/favorite")
    @RequiresLogin
    public R unfavoritePost(@PathVariable Long id) {
        cookPostService.unfavoritePost(id);
        return R.ok();
    }

    @Operation(summary = "发布动态", description = "发布新动态，支持关联菜谱、添加话题标签、位置信息等")
    @PostMapping
    @RequiresLogin
    public R<CookPostVO> createPost(@RequestBody CreatePostRequest request) {
        CookPosts post = cookPostService.createPost(request);
        return R.ok(cookPostService.getPostDetail(post.getId()));
    }

    @Operation(summary = "我的动态列表", description = "查询当前用户发布的动态列表，支持按状态筛选")
    @GetMapping("/my")
    @RequiresLogin
    public R<IPage<CookPostVO>> myPosts(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "20") Integer pageSize,
            @Parameter(description = "审核状态: pending=审核中, published=已通过, rejected=已驳回, 不传=全部")
            @RequestParam(required = false) String reviewStatus) {
        IPage<CookPostVO> page = cookPostService.pageMyPosts(reviewStatus, pageNum, pageSize);
        return R.ok(page);
    }

    @Operation(summary = "修改动态", description = "修改自己发布的动态内容")
    @PutMapping("/{id}")
    @RequiresLogin
    public R<CookPostVO> updatePost(@PathVariable Long id, @RequestBody CreatePostRequest request) {
        CookPostVO vo = cookPostService.updatePost(id, request);
        return R.ok(vo);
    }

    @Operation(summary = "修改重发动", description = "修改已驳回的动态并重新提交审核，状态改为待审核")
    @PutMapping("/{id}/resubmit")
    @RequiresLogin
    public R<CookPostVO> resubmitPost(@PathVariable Long id, @RequestBody CreatePostRequest request) {
        CookPostVO vo = cookPostService.resubmitPost(id, request);
        return R.ok(vo);
    }

    @Operation(summary = "删除动态", description = "删除自己发布的动态")
    @DeleteMapping("/{id}")
    @RequiresLogin
    public R deletePost(@PathVariable Long id) {
        cookPostService.deletePost(id);
        return R.ok();
    }

    @Operation(summary = "撤回动态", description = "撤回审核中的动态（仅 pending 状态可撤回）")
    @PutMapping("/{id}/withdraw")
    @RequiresLogin
    public R withdrawPost(@Parameter(description = "动态ID") @PathVariable Long id) {
        cookPostService.withdrawPost(id);
        return R.ok();
    }
}
