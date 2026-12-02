package com.ruoyi.cook.common.security;

import java.text.SimpleDateFormat;
import java.util.Date;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.cook.audit.domain.CookUserPenalties;
import com.ruoyi.cook.audit.mapper.CookUserPenaltiesMapper;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * 用户处罚状态守卫：按处罚结束时间判断是否仍生效，到期后按需恢复用户状态。
 */
@Service
public class UserPenaltyGuardService
{
    private static final String STATUS_NORMAL = "normal";
    private static final String STATUS_MUTED = "muted";
    private static final String STATUS_BANNED = "banned";
    private static final String PENALTY_MUTE = "mute";
    private static final String PENALTY_BAN = "ban";

    @Autowired
    private CookUsersMapper usersMapper;

    @Autowired
    private CookUserPenaltiesMapper userPenaltiesMapper;

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void assertNotBanned(Long userId)
    {
        assertPenaltyExpiredOrThrow(userId, STATUS_BANNED, PENALTY_BAN, "用户已被封禁，封禁截止时间：");
    }

    @Transactional(rollbackFor = Exception.class, propagation = Propagation.REQUIRES_NEW)
    public void assertCanSendMessage(Long userId)
    {
        assertPenaltyExpiredOrThrow(userId, STATUS_MUTED, PENALTY_MUTE, "用户已被禁言，禁言截止时间：");
    }

    private void assertPenaltyExpiredOrThrow(Long userId, String status, String penaltyType, String messagePrefix)
    {
        if (userId == null)
        {
            throw new ServiceException("请先登录");
        }
        CookUsers user = usersMapper.selectById(userId);
        if (user == null || user.getDeletedAt() != null)
        {
            throw new ServiceException("用户不存在");
        }
        if (!status.equals(user.getStatus()))
        {
            return;
        }

        CookUserPenalties penalty = userPenaltiesMapper.selectLatestEffectivePenalty(userId, penaltyType);
        if (penalty != null)
        {
            throw new ServiceException(messagePrefix + formatTime(penalty.getEndAt()));
        }
        restoreNormalStatus(userId, status);
    }

    private void restoreNormalStatus(Long userId, String expectedStatus)
    {
        usersMapper.update(null, new LambdaUpdateWrapper<CookUsers>()
                .eq(CookUsers::getId, userId)
                .eq(CookUsers::getStatus, expectedStatus)
                .isNull(CookUsers::getDeletedAt)
                .set(CookUsers::getStatus, STATUS_NORMAL)
                .set(CookUsers::getUpdatedAt, new Date()));
    }

    private String formatTime(Date time)
    {
        return time == null ? "永久" : new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(time);
    }
}
