package com.ruoyi.cook.interaction.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.cook.common.security.CookSecurityHelper;
import com.ruoyi.cook.interaction.domain.CookContentInteractions;
import com.ruoyi.cook.interaction.domain.vo.CookUserFollowVO;
import com.ruoyi.cook.interaction.mapper.CookContentInteractionsMapper;
import com.ruoyi.cook.interaction.service.IFollowService;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 关注业务实现类
 * 处理关注/取消关注、关注列表查询、关注状态检查，交互记录统一存入 cook_content_interactions 表
 */
@Service
public class FollowServiceImpl implements IFollowService {

    @Autowired
    private CookContentInteractionsMapper cookContentInteractionsMapper;

    @Autowired
    private CookUsersMapper cookUsersMapper;

    /**
     * 关注用户
     * 唯一索引 + DuplicateKeyException 防并发重复关注
     */
    @Override
    public void follow(Long targetUserId) {
        Long userId = requireUserId();
        validateTargetUserId(targetUserId);
        if (userId.equals(targetUserId)) {
            throw new com.ruoyi.common.core.exception.ServiceException("不能关注自己");
        }

        try {
            CookContentInteractions record = new CookContentInteractions();
            record.setUserId(userId);
            record.setTargetId(targetUserId);
            record.setTargetType("user");
            record.setActionType("follow");
            record.setStatus("active");
            record.setCreatedAt(new Date());
            record.setUpdatedAt(new Date());
            cookContentInteractionsMapper.insert(record);
        } catch (DuplicateKeyException e) {
            // 已有关注记录（active 或 inactive），从 inactive 恢复
            cookContentInteractionsMapper.update(null,
                    new LambdaUpdateWrapper<CookContentInteractions>()
                            .eq(CookContentInteractions::getUserId, userId)
                            .eq(CookContentInteractions::getTargetId, targetUserId)
                            .eq(CookContentInteractions::getTargetType, "user")
                            .eq(CookContentInteractions::getActionType, "follow")
                            .eq(CookContentInteractions::getStatus, "inactive")
                            .set(CookContentInteractions::getStatus, "active")
                            .set(CookContentInteractions::getUpdatedAt, new Date()));
        }
    }

    /**
     * 取消关注
     * 将对应关注记录的 status 置为 inactive，保留历史记录不删除
     */
    @Override
    public void unfollow(Long targetUserId) {
        Long userId = requireUserId();
        cookContentInteractionsMapper.update(null,
                new LambdaUpdateWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetId, targetUserId)
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getActionType, "follow")
                        .set(CookContentInteractions::getStatus, "inactive")
                        .set(CookContentInteractions::getUpdatedAt, new Date()));
    }

    /**
     * 获取当前用户关注列表
     * 查出 active 的关注记录，再关联 sys_user 表获取昵称和头像，按关注时间倒序返回
     */
    @Override
    public List<CookUserFollowVO> listFollowing() {
        Long userId = requireUserId();
        List<CookContentInteractions> list = cookContentInteractionsMapper.selectList(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getActionType, "follow")
                        .eq(CookContentInteractions::getStatus, "active")
                        .orderByDesc(CookContentInteractions::getCreatedAt));
        if (list.isEmpty()) {
            return List.of();
        }

        List<Long> targetIds = list.stream()
                .map(CookContentInteractions::getTargetId)
                .toList();
        List<CookUsers> users = cookUsersMapper.selectBatchIds(targetIds);

        Map<Long, CookUsers> userMap = new LinkedHashMap<>();
        for (CookUsers user : users) {
            if (user.getId() != null) {
                userMap.put(user.getId(), user);
            }
        }

        List<CookUserFollowVO> result = new ArrayList<>();
        for (CookContentInteractions f : list) {
            CookUserFollowVO vo = new CookUserFollowVO();
            vo.setUserId(f.getTargetId());
            vo.setFollowTime(f.getCreatedAt());
            CookUsers user = userMap.get(f.getTargetId());
            if (user != null) {
                vo.setNickName(user.getNickname());
                vo.setAvatar(user.getAvatarUrl());
            }
            result.add(vo);
        }
        return result;
    }

    /**
     * 检查当前用户是否已关注目标用户
     * 统计 action_type=follow & status=active 的记录条数>0 即已关注
     */
    @Override
    public boolean isFollowing(Long targetUserId) {
        Long userId = requireUserId();
        Long count = cookContentInteractionsMapper.selectCount(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetId, targetUserId)
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getActionType, "follow")
                        .eq(CookContentInteractions::getStatus, "active"));
        return count != null && count > 0;
    }

    /**
     * 获取当前登录用户的互相关注列表
     * 先查出我关注的人，再过滤出其中也关注了我的人
     */
    @Override
    public List<CookUserFollowVO> listMutualFollowing() {
        Long userId = requireUserId();

        // 1. 我关注的人
        List<CookContentInteractions> myFollows = cookContentInteractionsMapper.selectList(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getUserId, userId)
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getActionType, "follow")
                        .eq(CookContentInteractions::getStatus, "active"));
        if (myFollows.isEmpty()) {
            return List.of();
        }

        List<Long> targetIds = myFollows.stream()
                .map(CookContentInteractions::getTargetId)
                .toList();

        // 2. 这些被关注的人中，哪些也关注了我
        List<CookContentInteractions> backFollows = cookContentInteractionsMapper.selectList(
                new LambdaQueryWrapper<CookContentInteractions>()
                        .eq(CookContentInteractions::getTargetType, "user")
                        .eq(CookContentInteractions::getActionType, "follow")
                        .eq(CookContentInteractions::getStatus, "active")
                        .eq(CookContentInteractions::getTargetId, userId)
                        .in(CookContentInteractions::getUserId, targetIds));

        Set<Long> mutualIds = backFollows.stream()
                .map(CookContentInteractions::getUserId)
                .collect(Collectors.toSet());

        // 3. 从我的关注记录中过滤出互关的，保留 followTime
        List<CookContentInteractions> mutualFollows = myFollows.stream()
                .filter(f -> mutualIds.contains(f.getTargetId()))
                .toList();
        if (mutualFollows.isEmpty()) {
            return List.of();
        }

        // 4. 查用户信息
        List<Long> mutualTargetIds = mutualFollows.stream()
                .map(CookContentInteractions::getTargetId)
                .toList();
        List<CookUsers> users = cookUsersMapper.selectBatchIds(mutualTargetIds);
        Map<Long, CookUsers> userMap = new LinkedHashMap<>();
        for (CookUsers user : users) {
            if (user.getId() != null) {
                userMap.put(user.getId(), user);
            }
        }

        // 5. 构建 VO，按我关注的时间顺序
        List<CookUserFollowVO> result = new ArrayList<>();
        for (CookContentInteractions f : mutualFollows) {
            CookUserFollowVO vo = new CookUserFollowVO();
            vo.setUserId(f.getTargetId());
            vo.setFollowTime(f.getCreatedAt());
            CookUsers user = userMap.get(f.getTargetId());
            if (user != null) {
                vo.setNickName(user.getNickname());
                vo.setAvatar(user.getAvatarUrl());
            }
            result.add(vo);
        }
        return result;
    }

    private Long requireUserId() {
        return CookSecurityHelper.requireUserId();
    }

    private void validateTargetUserId(Long targetUserId) {
        if (targetUserId == null || targetUserId <= 0) {
            throw new com.ruoyi.common.core.exception.ServiceException("目标用户不存在");
        }
        CookUsers targetUser = cookUsersMapper.selectOne(new LambdaQueryWrapper<CookUsers>()
                .eq(CookUsers::getId, targetUserId)
                .isNull(CookUsers::getDeletedAt)
                .last("limit 1"));
        if (targetUser == null) {
            throw new com.ruoyi.common.core.exception.ServiceException("目标用户不存在");
        }
    }
}
