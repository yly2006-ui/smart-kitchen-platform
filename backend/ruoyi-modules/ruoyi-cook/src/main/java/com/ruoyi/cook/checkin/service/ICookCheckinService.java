
package com.ruoyi.cook.checkin.service;

import com.ruoyi.cook.checkin.dto.CheckinRequest;
import com.ruoyi.cook.checkin.vo.CheckinStatsVO;
import com.ruoyi.cook.checkin.vo.CheckinVO;

import java.util.List;

public interface ICookCheckinService {

    List<CheckinVO> getCheckinList();

    CheckinVO getCheckinDetail(Long checkinId);

    CheckinVO updateCheckin(Long checkinId, CheckinRequest request);

    void deleteCheckin(Long checkinId);

    CheckinStatsVO getCheckinStats();

    List<String> getCheckinCalendar(String yearMonth);
}
