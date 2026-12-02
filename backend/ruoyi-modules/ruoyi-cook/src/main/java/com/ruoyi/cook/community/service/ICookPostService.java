package com.ruoyi.cook.community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.cook.community.domain.CookPosts;
import com.ruoyi.cook.community.domain.vo.CookPostVO;
import com.ruoyi.cook.community.domain.vo.HotTopicVO;
import com.ruoyi.cook.community.dto.CreatePostRequest;
import com.ruoyi.cook.community.dto.SharePostRequest;

import java.util.Date;
import java.util.List;

/**
 * 社区帖子服务接口
 */
public interface ICookPostService {
    /**
     * 分页查询帖子列表
     *
     * @param type     筛选类型：null-全部，follow-关注用户，其他-菜谱分类编码
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页帖子视图对象
     */
    IPage<CookPostVO> pagePosts(String type, Integer pageNum, Integer pageSize);

    /**
     * 点赞帖子
     */
    void likePost(Long id);

    /**
     * 取消点赞帖子
     */
    void unlikePost(Long id);

    /**
     * 收藏帖子
     */
    void favoritePost(Long id);

    /**
     * 取消收藏帖子
     */
    void unfavoritePost(Long id);

    /**
     * 获取热门话题 TOP N
     *
     * @param limit 返回条数
     * @return 热门话题列表
     */
    List<HotTopicVO> listHotTopics(int limit);

    /**
     * 获取帖子详情
     *
     * @param id 帖子ID
     * @return 帖子详情视图对象
     */
    CookPostVO getPostDetail(Long id);

    /**
     * 分享动态给用户或群聊
     *
     * @param postId  动态ID
     * @param request 分享请求（targetType=user/group, targetId, text）
     */
    void sharePost(Long postId, SharePostRequest request);

    /**
     * 发布动态
     *
     * @param request 发布请求
     * @return 发布的动态实体
     */
    CookPosts createPost(CreatePostRequest request);

    /**
     * 判断用户某天是否发布了带"打卡"话题的动态
     *
     * @param userId 用户ID
     * @param date   日期
     * @return 是否已打卡
     */
    boolean hasCheckinToday(Long userId, Date date);

    /**
     * 分页查询当前用户的动态列表
     *
     * @param reviewStatus 审核状态: null-全部, pending-审核中, published-已通过, rejected-已驳回
     * @param pageNum      页码
     * @param pageSize     每页条数
     * @return 分页帖子视图对象
     */
    IPage<CookPostVO> pageMyPosts(String reviewStatus, Integer pageNum, Integer pageSize);

    /**
     * 修改动态
     *
     * @param id      动态ID
     * @param request 修改请求
     * @return 修改后的动态视图对象
     */
    CookPostVO updatePost(Long id, CreatePostRequest request);

    /**
     * 修改重发动
     *
     * @param id      动态ID
     * @param request 修改请求
     * @return 修改后的动态视图对象
     */
    CookPostVO resubmitPost(Long id, CreatePostRequest request);

    /**
     * 删除动态
     *
     * @param id 动态ID
     */
    void deletePost(Long id);

    /**
     * 撤回动态
     * 将审核中的动态撤回，状态变为草稿以便重新编辑
     *
     * @param id 动态ID
     */
    void withdrawPost(Long id);

    /**
     * 屏蔽动态（举报模块专用，不走审核流程）
     *
     * @param id     动态ID
     * @param reason 屏蔽原因
     */
    void blockPost(Long id, String reason);
}
