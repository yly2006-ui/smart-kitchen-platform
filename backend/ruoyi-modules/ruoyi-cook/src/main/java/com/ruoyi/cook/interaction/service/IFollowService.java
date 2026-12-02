package com.ruoyi.cook.interaction.service;

import com.ruoyi.cook.interaction.domain.vo.CookUserFollowVO;
import java.util.List;

/**
 * 用户关注服务接口
 */
public interface IFollowService {

    /**
     * 关注目标用户
     *
     * @param targetUserId 被关注用户ID
     */
    void follow(Long targetUserId);

    /**
     * 取消关注目标用户
     *
     * @param targetUserId 被取消关注的用户ID
     */
    void unfollow(Long targetUserId);

    /**
     * 获取当前登录用户的关注列表
     *
     * @return 关注用户 VO 列表，含昵称、头像、关注时间
     */
    List<CookUserFollowVO> listFollowing();

    /**
     * 判断当前用户是否已关注指定用户
     *
     * @param targetUserId 目标用户ID
     * @return true 已关注 / false 未关注
     */
    boolean isFollowing(Long targetUserId);

    /**
     * 获取当前登录用户的互相关注列表
     *
     * @return 互相关注用户 VO 列表（我关注 ta 且 ta 也关注我），含昵称、头像、关注时间
     */
    List<CookUserFollowVO> listMutualFollowing();
}
