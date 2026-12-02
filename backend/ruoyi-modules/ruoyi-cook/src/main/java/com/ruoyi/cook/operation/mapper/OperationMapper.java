package com.ruoyi.cook.operation.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.cook.operation.domain.Feedback;
import com.ruoyi.cook.operation.domain.MediaAsset;
import com.ruoyi.cook.operation.domain.MediaUploadSession;
import com.ruoyi.cook.operation.domain.Report;
import com.ruoyi.cook.operation.vo.FeedbackStatsVo;
import com.ruoyi.cook.operation.vo.FeedbackVO;
import com.ruoyi.cook.operation.vo.MediaAssetVo;
import com.ruoyi.cook.operation.vo.ReportStatsVo;
import com.ruoyi.cook.operation.vo.ReportVo;

/**
 * 运营域通用 Mapper。
 */
public interface OperationMapper
{
    List<FeedbackVO> selectMyFeedbacks(Long userId);

    FeedbackVO selectMyFeedbackDetail(@Param("id") Long id, @Param("userId") Long userId);

    int insertFeedback(Feedback feedback);

    List<FeedbackVO> selectAdminFeedbacks(@Param("status") String status, @Param("keyword") String keyword);

    FeedbackVO selectAdminFeedbackDetail(Long id);

    FeedbackStatsVo selectAdminFeedbackStats(@Param("status") String status, @Param("keyword") String keyword);

    int updateFeedback(Feedback feedback);

    List<ReportVo> selectMyReports(Long userId);

    ReportVo selectMyReportDetail(@Param("id") Long id, @Param("userId") Long userId);

    List<Report> selectReportsByUserAndTarget(@Param("reporterId") Long reporterId,
                                              @Param("targetType") String targetType,
                                              @Param("targetId") Long targetId);

    int insertReport(Report report);

    List<ReportVo> selectAdminReports(@Param("status") String status, @Param("targetType") String targetType);

    ReportVo selectAdminReportDetail(Long id);

    ReportStatsVo selectAdminReportStats(@Param("status") String status, @Param("targetType") String targetType);

    int updateReport(Report report);

    List<MediaAssetVo> selectAdminMediaAssets(@Param("fileType") String fileType, @Param("keyword") String keyword);

    MediaAsset selectMediaById(Long id);

    List<MediaAsset> selectMediaByIds(@Param("ids") List<Long> ids);

    MediaAssetVo selectMediaVoById(Long id);

    int insertMedia(MediaAsset mediaAsset);

    int updateMediaUrl(@Param("id") Long id, @Param("url") String url);

    int updateMediaAfterOssUpload(@Param("id") Long id, @Param("url") String url, @Param("status") String status,
            @Param("sizeBytes") Long sizeBytes, @Param("metadataJson") String metadataJson);

    int updateMediaTranscodeStart(@Param("id") Long id, @Param("status") String status,
            @Param("metadataJson") String metadataJson);

    int updateMediaTranscodeSuccess(@Param("id") Long id, @Param("status") String status,
            @Param("hlsUrl") String hlsUrl, @Param("metadataJson") String metadataJson);

    int updateMediaTranscodeFailure(@Param("id") Long id, @Param("status") String status,
            @Param("metadataJson") String metadataJson);

    MediaUploadSession selectReusableUploadSession(@Param("ownerId") Long ownerId,
            @Param("fingerprint") String fingerprint, @Param("sizeBytes") Long sizeBytes);

    MediaUploadSession selectUploadSessionById(@Param("sessionId") String sessionId, @Param("ownerId") Long ownerId);

    int insertUploadSession(MediaUploadSession session);

    int updateUploadSessionStatus(@Param("sessionId") String sessionId, @Param("ownerId") Long ownerId,
            @Param("status") String status, @Param("errorMessage") String errorMessage);

    int completeUploadSession(@Param("sessionId") String sessionId, @Param("ownerId") Long ownerId,
            @Param("status") String status, @Param("mediaId") Long mediaId, @Param("errorMessage") String errorMessage);

    int cancelUploadSession(@Param("sessionId") String sessionId, @Param("ownerId") Long ownerId);
}
