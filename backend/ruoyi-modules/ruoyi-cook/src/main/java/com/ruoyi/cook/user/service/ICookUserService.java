
package com.ruoyi.cook.user.service;

import com.ruoyi.cook.user.dto.UserInterestsRequest;
import com.ruoyi.cook.user.dto.UserUpdateRequest;
import com.ruoyi.cook.user.vo.UserProfileVO;

import java.util.List;

public interface ICookUserService {

    UserProfileVO getCurrentUserInfo(Long userId);

    UserProfileVO updateUserInfo(Long userId, UserUpdateRequest request);

    void updateUserInterests(Long userId, UserInterestsRequest request);

    UserProfileVO getUserProfile(Long userId);

    List<UserProfileVO> getRecommendedUsers();

    void followUser(Long userId, Long targetUserId);

    void unfollowUser(Long userId, Long targetUserId);
}
