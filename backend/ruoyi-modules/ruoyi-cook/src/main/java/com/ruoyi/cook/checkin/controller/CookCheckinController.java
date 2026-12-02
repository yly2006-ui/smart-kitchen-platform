
package com.ruoyi.cook.checkin.controller;

import com.ruoyi.cook.checkin.dto.CheckinRequest;
import com.ruoyi.cook.checkin.service.ICookCheckinService;
import com.ruoyi.cook.checkin.vo.CheckinStatsVO;
import com.ruoyi.cook.checkin.vo.CheckinVO;
import com.ruoyi.common.core.domain.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/checkins")
@RequiredArgsConstructor
@Tag(name = "打卡管理", description = "用户打卡记录、统计等接口（通过Token自动解析用户身份）")
public class CookCheckinController {

    private final ICookCheckinService cookCheckinService;

    @Operation(summary = "打卡列表", description = "分页查询当前用户打卡记录，返回打卡ID、菜谱信息、照片、心得、时间")
    @GetMapping
    public R<List<CheckinVO>> getCheckinList() {
        List<CheckinVO> list = cookCheckinService.getCheckinList();
        return R.ok(list);
    }

    @Operation(summary = "打卡详情", description = "单条打卡记录详情，id为动态ID")
    @GetMapping("/{id}")
    public R<CheckinVO> getCheckinDetail(@PathVariable Long id) {
        CheckinVO checkin = cookCheckinService.getCheckinDetail(id);
        return R.ok(checkin);
    }

    @Operation(summary = "编辑打卡", description = "修改照片或心得，id为动态ID")
    @PutMapping("/{id}")
    public R<CheckinVO> updateCheckin(@PathVariable Long id, @RequestBody CheckinRequest request) {
        CheckinVO checkin = cookCheckinService.updateCheckin(id, request);
        return R.ok(checkin);
    }

    @Operation(summary = "删除打卡", description = "删除打卡记录，id为动态ID")
    @DeleteMapping("/{id}")
    public R<Void> deleteCheckin(@PathVariable Long id) {
        cookCheckinService.deleteCheckin(id);
        return R.ok();
    }

    @Operation(summary = "打卡统计", description = "返回累计次数、本月次数、连续天数")
    @GetMapping("/stats")
    public R<CheckinStatsVO> getCheckinStats() {
        CheckinStatsVO stats = cookCheckinService.getCheckinStats();
        return R.ok(stats);
    }

    @Operation(summary = "打卡日历", description = "传入年月，返回当月打卡日期数组")
    @GetMapping("/calendar")
    public R<List<String>> getCheckinCalendar(@RequestParam String yearMonth) {
        List<String> calendar = cookCheckinService.getCheckinCalendar(yearMonth);
        return R.ok(calendar);
    }
}
