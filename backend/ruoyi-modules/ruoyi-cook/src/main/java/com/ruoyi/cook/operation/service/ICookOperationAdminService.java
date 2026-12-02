package com.ruoyi.cook.operation.service;

import java.util.List;
import org.springframework.web.multipart.MultipartFile;
import com.ruoyi.cook.common.domain.vo.PageVo;
import com.ruoyi.cook.message.vo.GroupNoticeVo;
import com.ruoyi.cook.operation.dto.FeedbackHandleRequest;
import com.ruoyi.cook.operation.dto.ReportHandleRequest;
import com.ruoyi.cook.operation.enums.PenaltyDurationType;
import com.ruoyi.cook.operation.vo.AdminDashboardSummaryVo;
import com.ruoyi.cook.operation.vo.AdminGroupVo;
import com.ruoyi.cook.operation.vo.AdminUserVo;
import com.ruoyi.cook.operation.vo.CategoryRatioVo;
import com.ruoyi.cook.operation.vo.DashboardTrendPointVo;
import com.ruoyi.cook.operation.vo.FeedbackVO;
import com.ruoyi.cook.operation.vo.MediaAssetVo;
import com.ruoyi.cook.operation.vo.RecentOperationLogVo;
import com.ruoyi.cook.operation.vo.ReportStatsVo;
import com.ruoyi.cook.operation.vo.ReportVo;

/**
 * 管理端运营服务。
 */
public interface ICookOperationAdminService
{
    AdminDashboardSummaryVo getDashboardSummary();

    List<DashboardTrendPointVo> listUserGrowthTrend();

    List<CategoryRatioVo> listRecipeCategoryRatios();

    List<RecentOperationLogVo> listRecentOperationLogs(Integer limit);

    PageVo<MediaAssetVo> listMediaAssets(String fileType, String keyword, Integer page, Integer pageSize);

    MediaAssetVo getMediaAsset(Long id);

    MediaAssetVo uploadImage(MultipartFile file);

    PageVo<FeedbackVO> listFeedbacks(String status, String keyword, Integer page, Integer pageSize);

    FeedbackVO getFeedbackDetail(Long id);

    FeedbackVO handleFeedback(Long id, FeedbackHandleRequest request);

    PageVo<ReportVo> listReports(String status, String targetType, Integer page, Integer pageSize);

    ReportVo getReportDetail(Long id);

    ReportVo handleReport(Long id, ReportHandleRequest request);

    PageVo<AdminUserVo> listUsers(String status, String keyword, Integer page, Integer pageSize);

    AdminUserVo getUserDetail(Long id);

    void muteUser(Long id, PenaltyDurationType durationType, String reason);

    void banUser(Long id, PenaltyDurationType durationType, String reason);

    void unblockUser(Long id, String reason);

    PageVo<AdminGroupVo> listGroups(String keyword, Integer page, Integer pageSize);

    AdminGroupVo getGroupDetail(Long id);

    void dissolveGroup(Long id, String reason);

    void warnGroup(Long id, String reason);

    PageVo<GroupNoticeVo> listGroupNotices(Long groupId, Integer page, Integer pageSize);

    void deleteGroupNotice(Long groupId, Long noticeId);
}
