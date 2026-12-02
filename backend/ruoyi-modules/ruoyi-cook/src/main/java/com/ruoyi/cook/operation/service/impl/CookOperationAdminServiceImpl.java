package com.ruoyi.cook.operation.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Collections;
import java.util.stream.Collectors;
import java.io.IOException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.common.security.utils.SecurityUtils;
import com.alibaba.fastjson2.JSON;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.ruoyi.cook.group.domain.CookGroupNotices;
import com.ruoyi.cook.message.vo.GroupNoticeVo;
import com.ruoyi.cook.message.websocket.ChatWebSocketHandler;
import com.ruoyi.cook.audit.domain.CookAdminOperationLogs;
import com.ruoyi.cook.audit.mapper.CookAdminOperationLogsMapper;
import com.ruoyi.cook.common.domain.vo.PageVo;
import com.ruoyi.cook.common.security.CookSecurityHelper;
import com.ruoyi.cook.operation.domain.Feedback;
import com.ruoyi.cook.operation.domain.Report;
import com.ruoyi.cook.operation.domain.UserPenalty;
import com.ruoyi.cook.operation.dto.FeedbackHandleRequest;
import com.ruoyi.cook.operation.dto.ReportHandleRequest;
import com.ruoyi.cook.operation.enums.PenaltyDurationType;
import com.ruoyi.cook.operation.mapper.OperationAdminMapper;
import com.ruoyi.cook.operation.mapper.OperationMapper;
import com.ruoyi.cook.operation.service.ICookOperationService;
import com.ruoyi.cook.operation.service.ICookOperationAdminService;
import com.ruoyi.cook.operation.vo.AdminDashboardSummaryVo;
import com.ruoyi.cook.operation.vo.AdminGroupMemberVo;
import com.ruoyi.cook.operation.vo.AdminGroupVo;
import com.ruoyi.cook.operation.vo.AdminUserRecentActivityVo;
import com.ruoyi.cook.operation.vo.AdminUserVo;
import com.ruoyi.cook.operation.vo.CategoryRatioVo;
import com.ruoyi.cook.operation.vo.DashboardTrendPointVo;
import com.ruoyi.cook.operation.vo.FeedbackStatsVo;
import com.ruoyi.cook.operation.vo.FeedbackVO;
import com.ruoyi.cook.operation.vo.MediaAssetVo;
import com.ruoyi.cook.operation.vo.RecentOperationLogVo;
import com.ruoyi.cook.operation.vo.ReportVo;
import com.ruoyi.cook.operation.vo.ReportStatsVo;
import com.ruoyi.cook.user.domain.CookUsers;
import com.ruoyi.cook.user.mapper.CookUsersMapper;
import com.ruoyi.cook.group.mapper.CookGroupNoticesMapper;

/**
 * 缁狅紕鎮婄粩顖濈箥閽€銉︽箛閸斺€崇杽閻滆埇鈧?
 * <p>
 * 鏉╂瑩鍣风紒鐔剁婢跺嫮鎮婃禒顏囥€冮惄妯糕偓浣界枂閹绢厼娴橀妴浣稿冀妫ｅ牄鈧椒濡囬幎銉ｂ偓浣烘暏閹村嘲顦╃純姘嫲缂囥倗绮嶅▽鑽ゆ倞閵?
 * 閸忔娊鏁崝銊ょ稊娴兼艾鍟撻崗?cook_admin_operation_logs閿涘奔绌舵禍搴℃倵閸欐媽鎷峰┃顖樷偓?
 * </p>
 */
@Service
public class CookOperationAdminServiceImpl implements ICookOperationAdminService
{
    private static final int DEFAULT_PAGE = 1;
    private static final int DEFAULT_PAGE_SIZE = 20;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int USER_RECENT_ACTIVITY_LIMIT = 3;

    @Autowired
    private OperationMapper operationMapper;

    @Autowired
    private ICookOperationService operationService;

    @Autowired
    private OperationAdminMapper operationAdminMapper;

    @Autowired
    private CookUsersMapper userMapper;

    @Autowired
    private CookAdminOperationLogsMapper adminOperationLogMapper;

    @Autowired
    private CookGroupNoticesMapper groupNoticesMapper;

    @Autowired
    private ChatWebSocketHandler chatWebSocketHandler;

    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public AdminDashboardSummaryVo getDashboardSummary()
    {
        AdminDashboardSummaryVo summary = operationAdminMapper.selectDashboardSummary();
        if (summary == null)
        {
            summary = new AdminDashboardSummaryVo();
        }
        summary.setWebsocketOnlineUserCount(chatWebSocketHandler.getOnlineUserCount());
        long todayPeak = chatWebSocketHandler.getPeakOnlineUserCount(LocalDate.now());
        long yesterdayPeak = chatWebSocketHandler.getPeakOnlineUserCount(LocalDate.now().minusDays(1));
        summary.setWebsocketOnlinePeakChangePercent(calculateChangePercent(todayPeak, yesterdayPeak));
        return summary;
    }

    @Override
    public List<DashboardTrendPointVo> listUserGrowthTrend()
    {
        List<DashboardTrendPointVo> rows = operationAdminMapper.selectUserGrowthTrend(7);
        Map<String, Long> valueByDate = rows == null ? Collections.emptyMap() : rows.stream()
                .collect(Collectors.toMap(DashboardTrendPointVo::getDate, DashboardTrendPointVo::getValue,
                        (left, right) -> right));
        List<DashboardTrendPointVo> result = new ArrayList<>();
        LocalDate startDate = LocalDate.now().minusDays(6);
        for (int i = 0; i < 7; i++)
        {
            String date = startDate.plusDays(i).toString();
            DashboardTrendPointVo point = new DashboardTrendPointVo();
            point.setDate(date);
            point.setValue(valueByDate.getOrDefault(date, 0L));
            result.add(point);
        }
        return result;
    }

    @Override
    public List<CategoryRatioVo> listRecipeCategoryRatios()
    {
        return operationAdminMapper.selectRecipeCategoryRatios();
    }

    @Override
    public List<RecentOperationLogVo> listRecentOperationLogs(Integer limit)
    {
        int safeLimit = limit == null || limit < 1 ? 10 : Math.min(limit, 50);
        return operationAdminMapper.selectRecentOperationLogs(safeLimit);
    }

    @Override
    public PageVo<MediaAssetVo> listMediaAssets(String fileType, String keyword, Integer page, Integer pageSize)
    {
        startPage(page, pageSize);
        List<MediaAssetVo> rows = operationMapper.selectAdminMediaAssets(fileType, keyword);
        return toPage(rows);
    }

    @Override
    public MediaAssetVo getMediaAsset(Long id)
    {
        return operationService.getMediaAsset(id);
    }

    @Override
    public MediaAssetVo uploadImage(MultipartFile file)
    {
        return operationService.uploadImage(file);
    }

    @Override
    public PageVo<FeedbackVO> listFeedbacks(String status, String keyword, Integer page, Integer pageSize)
    {
        startPage(page, pageSize);
        List<FeedbackVO> rows = operationMapper.selectAdminFeedbacks(status, keyword);
        PageVo<FeedbackVO> result = toPage(rows);
        FeedbackStatsVo stats = operationMapper.selectAdminFeedbackStats(status, keyword);
        result.setStats(stats);
        result.setTotalUnreadCount(stats.getPending());
        return result;
    }

    @Override
    public FeedbackVO getFeedbackDetail(Long id)
    {
        FeedbackVO detail = operationMapper.selectAdminFeedbackDetail(id);
        if (detail == null)
        {
            throw new ServiceException("反馈不存在");
        }
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public FeedbackVO handleFeedback(Long id, FeedbackHandleRequest request)
    {
        FeedbackVO before = getFeedbackDetail(id);
        Feedback feedback = new Feedback();
        feedback.setId(id);
        feedback.setStatus(request.getStatus());
        feedback.setReplyContent(request.getReplyContent());
        feedback.setRepliedAt(LocalDateTime.now());
        operationMapper.updateFeedback(feedback);
        FeedbackVO after = getFeedbackDetail(id);
        writeAdminLog("feedback", id, "handle", before, after, "处理用户反馈");
        return after;
    }

    @Override
    public PageVo<ReportVo> listReports(String status, String targetType, Integer page, Integer pageSize)
    {
        startPage(page, pageSize);
        List<ReportVo> rows = operationMapper.selectAdminReports(status, targetType);
        PageVo<ReportVo> result = toPage(rows);
        ReportStatsVo stats = operationMapper.selectAdminReportStats(status, targetType);
        result.setStats(stats);
        result.setTotalUnreadCount(stats.getPending());
        return result;
    }

    @Override
    public ReportVo getReportDetail(Long id)
    {
        ReportVo detail = operationMapper.selectAdminReportDetail(id);
        if (detail == null)
        {
            throw new ServiceException("举报不存在");
        }
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ReportVo handleReport(Long id, ReportHandleRequest request)
    {
        Long adminId = requireAdminId();
        ReportVo before = getReportDetail(id);
        Report report = new Report();
        report.setId(id);
        report.setStatus(request.getStatus());
        report.setHandleResult(request.getHandleResult());
        report.setHandlerId(adminId);
        report.setHandledAt(LocalDateTime.now());
        operationMapper.updateReport(report);
        ReportVo after = getReportDetail(id);
        writeAdminLog("report", id, "handle", before, after, "处理内容举报");
        return after;
    }

    @Override
    public PageVo<AdminUserVo> listUsers(String status, String keyword, Integer page, Integer pageSize)
    {
        startPage(page, pageSize);
        List<AdminUserVo> rows = operationAdminMapper.selectAdminUsers(status, keyword);
        return toPage(rows);
    }

    @Override
    public AdminUserVo getUserDetail(Long id)
    {
        AdminUserVo detail = operationAdminMapper.selectAdminUserDetail(id);
        if (detail == null)
        {
            throw new ServiceException("用户不存在");
        }
        List<AdminUserRecentActivityVo> activities =
                operationAdminMapper.selectAdminUserRecentActivities(id, USER_RECENT_ACTIVITY_LIMIT);
        detail.setRecentActivities(activities == null ? Collections.emptyList() : activities);
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void muteUser(Long id, PenaltyDurationType durationType, String reason)
    {
        changeUserStatus(id, "muted", "mute", normalizePenaltyReason(reason),
                requirePenaltyDuration(durationType));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void banUser(Long id, PenaltyDurationType durationType, String reason)
    {
        changeUserStatus(id, "banned", "ban", normalizePenaltyReason(reason),
                requirePenaltyDuration(durationType));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void unblockUser(Long id, String reason)
    {
        changeUserStatus(id, "normal", "unblock", reason == null ? "解除处罚" : reason, null);
    }

    @Override
    public PageVo<AdminGroupVo> listGroups(String keyword, Integer page, Integer pageSize)
    {
        startPage(page, pageSize);
        List<AdminGroupVo> rows = operationAdminMapper.selectAdminGroups(keyword);
        return toPage(rows);
    }

    @Override
    public AdminGroupVo getGroupDetail(Long id)
    {
        AdminGroupVo detail = operationAdminMapper.selectAdminGroupDetail(id);
        if (detail == null)
        {
            throw new ServiceException("群组不存在");
        }
        if (detail.getConversationId() != null)
        {
            detail.setMembers(operationAdminMapper.selectAdminGroupMembers(detail.getConversationId()));
        }
        List<CookGroupNotices> notices = groupNoticesMapper.selectList(
                new LambdaQueryWrapper<CookGroupNotices>()
                        .eq(CookGroupNotices::getGroupId, id)
                        .isNull(CookGroupNotices::getDeletedAt)
                        .orderByDesc(CookGroupNotices::getCreatedAt)
                        .last("LIMIT 5"));
        detail.setNotices(toNoticeVos(notices));
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void warnGroup(Long id, String reason)
    {
        AdminGroupVo before = getGroupDetail(id);
        if (before == null || "dissolved".equals(before.getStatus()))
        {
            throw new ServiceException("群组已解散或不存在");
        }
        operationAdminMapper.warnGroup(id);
        AdminGroupVo after = getGroupDetail(id);
        writeAdminLog("group", id, "warn", before, after, reason == null ? "警告群组" : reason);

        // insert system notice for warn
        String title = "群组警告通知";
        String content = "群组「" + before.getName() + "」已被管理员警告。";
        if (reason != null) content += "原因：" + reason;
        operationAdminMapper.insertSysNotice(title, "1", content, "0", SecurityUtils.getUsername(), new Date(), id);

        // 推送警告通知给群成员
        pushGroupEvent(before.getConversationId(), "group_warned", id, before.getName(), reason);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void dissolveGroup(Long id, String reason)
    {
        AdminGroupVo before = getGroupDetail(id);
        if (before == null || "dissolved".equals(before.getStatus()))
        {
            throw new ServiceException("群组已解散或不存在");
        }
        Long conversationId = before.getConversationId();

        // insert system notice before cleanup (need group info)
        String title = "群组解散通知";
        String content = "群组「" + before.getName() + "」已被管理员解散。";
        if (reason != null) content += "原因：" + reason;
        operationAdminMapper.insertSysNotice(title, "1", content, "0", SecurityUtils.getUsername(), new Date(), id);

        if (conversationId != null)
        {
            // 在 DB 更新前获取成员列表，用于推送
            List<Long> memberUserIds = operationAdminMapper.selectAdminGroupMembers(conversationId)
                    .stream().map(AdminGroupMemberVo::getUserId).collect(Collectors.toList());
            operationAdminMapper.softDeleteMessagesByConversationId(conversationId);
            operationAdminMapper.updateMembersStatusByConversationId(conversationId, "removed");
            // 推送解散通知
            pushGroupEvent(memberUserIds, "group_dissolved", id, before.getName(), reason);
        }
        operationAdminMapper.dissolveGroup(id);
        writeAdminLog("group", id, "dissolve", before, null, reason == null ? "解散群组" : reason);
    }

    /**
     * 缂佺喍绔存径鍕倞閻劍鍩涢悩鑸碘偓浣稿綁閺囪揪绱伴弨鍦Ц閹降鈧礁鍟撴径鍕稈鐠佹澘缍嶉妴浣剿夌€孤ゎ吀閺冦儱绻旈妴?     */
    @Override
    public PageVo<GroupNoticeVo> listGroupNotices(Long groupId, Integer page, Integer pageSize)
    {
        startPage(page, pageSize);
        List<CookGroupNotices> rows = groupNoticesMapper.selectList(
                new LambdaQueryWrapper<CookGroupNotices>()
                        .eq(CookGroupNotices::getGroupId, groupId)
                        .isNull(CookGroupNotices::getDeletedAt)
                        .orderByDesc(CookGroupNotices::getCreatedAt));
        return toPage(toNoticeVos(rows));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteGroupNotice(Long groupId, Long noticeId)
    {
        CookGroupNotices notice = groupNoticesMapper.selectById(noticeId);
        if (notice == null || !groupId.equals(notice.getGroupId()) || notice.getDeletedAt() != null)
        {
            throw new ServiceException("公告不存在");
        }
        notice.setDeletedAt(new java.util.Date());
        groupNoticesMapper.updateById(notice);
        writeAdminLog("group_notice", noticeId, "delete", null, null, "删除群公告");
    }

    private List<GroupNoticeVo> toNoticeVos(List<CookGroupNotices> entities)
    {
        if (entities == null || entities.isEmpty()) return Collections.emptyList();
        List<Long> userIds = entities.stream().map(CookGroupNotices::getPublisherId).distinct().collect(Collectors.toList());
        Map<Long, String> nameMap = userMapper.selectBatchIds(userIds).stream()
                .collect(Collectors.toMap(CookUsers::getId, CookUsers::getNickname, (a, b) -> a));
        return entities.stream().map(e -> {
            GroupNoticeVo vo = new GroupNoticeVo();
            vo.setId(e.getId());
            vo.setGroupId(e.getGroupId());
            vo.setTitle(e.getTitle());
            vo.setContent(e.getContent());
            vo.setPublisherId(e.getPublisherId());
            vo.setPublisherName(nameMap.get(e.getPublisherId()));
            vo.setPublisherRole(e.getPublisherRole());
            vo.setCreatedAt(e.getCreatedAt());
            return vo;
        }).collect(Collectors.toList());
    }

    private void changeUserStatus(Long id, String status, String action, String reason, PenaltyDurationType durationType)
    {
        Long adminId = requireAdminId();
        AdminUserVo before = getUserDetail(id);
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endAt = durationType == null ? null : durationType.resolveEndAt(now);
        CookUsers user = new CookUsers();
        user.setId(id);
        user.setStatus(status);
        if (userMapper.updateCookUsers(user) <= 0)
        {
            throw new ServiceException("用户不存在");
        }
        UserPenalty penalty = new UserPenalty();
        penalty.setUserId(id);
        penalty.setPenaltyType(action);
        penalty.setReason(reason);
        penalty.setStartAt(now);
        penalty.setEndAt(endAt);
        penalty.setOperatorId(adminId);
        operationAdminMapper.insertUserPenalty(penalty);
        AdminUserVo after = getUserDetail(id);
        writeAdminLog("user", id, action, before, after, reason);
    }

    private String normalizePenaltyReason(String reason)
    {
        if (StringUtils.isBlank(reason))
        {
            throw new ServiceException("处罚理由不能为空");
        }
        return reason.trim();
    }

    private PenaltyDurationType requirePenaltyDuration(PenaltyDurationType durationType)
    {
        if (durationType == null)
        {
            throw new ServiceException("处罚时长不能为空");
        }
        return durationType;
    }

    private void assertMediaExists(Long mediaId)
    {
        MediaAssetVo media = operationMapper.selectMediaVoById(mediaId);
        if (media == null)
        {
            throw new ServiceException("轮播图资源不存在");
        }
    }

    private void startPage(Integer page, Integer pageSize)
    {
        int safePage = page == null || page < 1 ? DEFAULT_PAGE : page;
        int safePageSize = pageSize == null || pageSize < 1 ? DEFAULT_PAGE_SIZE : Math.min(pageSize, MAX_PAGE_SIZE);
        PageHelper.startPage(safePage, safePageSize);
    }

    private <T> PageVo<T> toPage(List<T> rows)
    {
        PageInfo<T> pageInfo = PageInfo.of(rows);
        return new PageVo<>(pageInfo.getPageNum(), pageInfo.getPageSize(), pageInfo.getTotal(), rows);
    }

    private String calculateChangePercent(long today, long yesterday)
    {
        BigDecimal percent;
        if (yesterday == 0L)
        {
            percent = today == 0L ? new BigDecimal("0.0") : new BigDecimal("100.0");
        }
        else
        {
            percent = BigDecimal.valueOf(today - yesterday)
                    .multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(yesterday), 1, RoundingMode.HALF_UP);
        }
        return formatChangePercent(percent);
    }

    private String formatChangePercent(BigDecimal percent)
    {
        BigDecimal normalized = percent.setScale(1, RoundingMode.HALF_UP);
        if (normalized.compareTo(BigDecimal.ZERO) > 0)
        {
            return "+" + normalized.toPlainString();
        }
        return normalized.toPlainString();
    }

    /**
     * 鐎孤ゎ吀閺冦儱绻旂紒鐔剁閸忋儱褰涢妴?
     * before / after 闁棄绨崚妤€瀵叉穱婵嗙摠閿涘奔绌舵禍搴℃倵缂侇叀鎷烽弻銉уЦ閹礁褰夐崠鏍ㄦ降濠ф劑鈧?
     */
    private void writeAdminLog(String bizType, Long bizId, String action, Object before, Object after, String remark)
    {
        CookAdminOperationLogs log = new CookAdminOperationLogs();
        log.setAdminId(requireAdminId());
        log.setBizType(bizType);
        log.setBizId(bizId);
        log.setAction(action);
        log.setBeforeJson(before == null ? null : JSON.toJSONString(before));
        log.setAfterJson(after == null ? null : JSON.toJSONString(after));
        log.setRemark(remark);
        adminOperationLogMapper.insertCookAdminOperationLogs(log);
    }

    /**
     * 向群成员推送 WebSocket 通知（警告/解散等)
     */
    private void pushGroupEvent(List<Long> memberUserIds, String eventType, Long groupId, String groupName, String reason)
    {
        try
        {
            Map<String, Object> data = new java.util.HashMap<>();
            data.put("groupId", groupId);
            data.put("groupName", groupName);
            if (reason != null) data.put("reason", reason);
            chatWebSocketHandler.pushToUsers(memberUserIds, eventType, data);
        }
        catch (IOException ignored)
        {
        }
    }

    /**
     * 向群成员推送 WebSocket 通知，自动查询成员列表
     */
    private void pushGroupEvent(Long conversationId, String eventType, Long groupId, String groupName, String reason)
    {
        if (conversationId == null) return;
        List<Long> memberUserIds = operationAdminMapper.selectAdminGroupMembers(conversationId)
                .stream().map(AdminGroupMemberVo::getUserId).collect(Collectors.toList());
        pushGroupEvent(memberUserIds, eventType, groupId, groupName, reason);
    }

    private Long requireAdminId()
    {
        return CookSecurityHelper.requireUserId();
    }
}
