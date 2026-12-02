
package com.ruoyi.cook.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ruoyi.cook.interaction.domain.CookContentInteractions;
import com.ruoyi.cook.interaction.mapper.CookContentInteractionsMapper;
import com.ruoyi.cook.user.dto.UserInterestsRequest;
import com.ruoyi.cook.user.dto.UserUpdateRequest;
import com.ruoyi.cook.user.service.ICookUserService;
import com.ruoyi.cook.user.vo.UserProfileVO;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class CookUserServiceImpl implements ICookUserService {

    private final CookUsersMapper cookUsersMapper;
    private final CookContentInteractionsMapper cookContentInteractionsMapper;
    private final ObjectMapper objectMapper;

    @Override
    public UserProfileVO getCurrentUserInfo(Long userId) {
        CookUsers user = cookUsersMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        return convertToVO(user);
    }

    @Override
    @Transactional
    public UserProfileVO updateUserInfo(Long userId, UserUpdateRequest request) {
        CookUsers user = cookUsersMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        if (request.getNickname() != null) {
            user.setNickname(request.getNickname());
        }
        if (request.getAvatarUrl() != null) {
            user.setAvatarUrl(request.getAvatarUrl());
        }
        if (request.getGender() != null) {
            user.setGender(request.getGender().toString());
        }
        if (request.getBirthday() != null) {
            user.setBirthday(request.getBirthday());
        }
        if (request.getRegion() != null) {
            user.setRegion(request.getRegion());
        }
        if (request.getBio() != null) {
            user.setBio(request.getBio());
        }

        cookUsersMapper.updateById(user);
        return convertToVO(user);
    }

    @Override
    @Transactional
    public void updateUserInterests(Long userId, UserInterestsRequest request) {
        CookUsers user = cookUsersMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }

        try {
            String interestTagsJson = objectMapper.writeValueAsString(request.getInterestTags());
            user.setInterestTagsJson(interestTagsJson);
        } catch (JsonProcessingException e) {
            throw new ServiceException("兴趣标签序列化失败");
        }

        cookUsersMapper.updateById(user);
    }

    @Override
    public UserProfileVO getUserProfile(Long userId) {
        CookUsers user = cookUsersMapper.selectById(userId);
        if (user == null) {
            throw new ServiceException("用户不存在");
        }
        return convertToVO(user);
    }

    @Override
    public List<UserProfileVO> getRecommendedUsers() {
        List<CookUsers> users = cookUsersMapper.selectList(
                new LambdaQueryWrapper<CookUsers>()
                        .eq(CookUsers::getStatus, "normal")
                        .last("LIMIT 10")
        );
        return users.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void followUser(Long userId, Long targetUserId) {
        if (userId.equals(targetUserId)) {
            throw new ServiceException("不能关注自己");
        }

        CookContentInteractions existing = cookContentInteractionsMapper.selectOne(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getTargetId, targetUserId)
                        .eq(CookContentInteractions::getActionType, "follow")
        );

        if (existing != null) {
            return;
        }

        CookContentInteractions interaction = new CookContentInteractions();
        interaction.setUserId(userId);
        interaction.setTargetType("user");
        interaction.setTargetId(targetUserId);
        interaction.setActionType("follow");
        interaction.setCreatedAt(new Date());

        cookContentInteractionsMapper.insert(interaction);
    }

    @Override
    @Transactional
    public void unfollowUser(Long userId, Long targetUserId) {
        cookContentInteractionsMapper.delete(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getTargetId, targetUserId)
                        .eq(CookContentInteractions::getActionType, "follow")
        );
    }

    private UserProfileVO convertToVO(CookUsers user) {
        UserProfileVO vo = new UserProfileVO();
        vo.setUserId(user.getId());
        vo.setPhone(user.getPhone());
        vo.setNickname(user.getNickname());
        vo.setAvatarUrl(user.getAvatarUrl());
        vo.setGender(user.getGender());
        vo.setBirthday(user.getBirthday());
        vo.setRegion(user.getRegion());
        vo.setBio(user.getBio());
        vo.setStatus(user.getStatus());
        vo.setCreatedAt(user.getCreatedAt());

        if (user.getInterestTagsJson() != null) {
            try {
                vo.setInterestTags(objectMapper.readValue(user.getInterestTagsJson(),
                        new TypeReference<List<String>>() {
                        }));
            } catch (JsonProcessingException e) {
                vo.setInterestTags(new ArrayList<>());
            }
        } else {
            vo.setInterestTags(new ArrayList<>());
        }

        // 查询关注列表
        vo.setFollowingIds(getFollowingIds(user.getId()));
        // 查询粉丝列表
        vo.setFollowerIds(getFollowerIds(user.getId()));

        return vo;
    }

    private List<Long> getFollowingIds(Long userId) {
        List<CookContentInteractions> follows = cookContentInteractionsMapper.selectList(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getActionType, "follow")
        );
        return follows.stream()
                .map(CookContentInteractions::getTargetId)
                .collect(Collectors.toList());
    }

    private List<Long> getFollowerIds(Long userId) {
        List<CookContentInteractions> followers = cookContentInteractionsMapper.selectList(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getTargetId, userId)
                        .eq(CookContentInteractions::getActionType, "follow")
        );
        return followers.stream()
                .map(CookContentInteractions::getUserId)
                .collect(Collectors.toList());
    }
}
