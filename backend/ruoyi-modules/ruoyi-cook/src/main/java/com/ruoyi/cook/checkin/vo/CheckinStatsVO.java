
package com.ruoyi.cook.checkin.vo;

import lombok.Data;

@Data
public class CheckinStatsVO {
    private Integer totalCheckins;
    private Integer currentMonthCheckins;
    private Integer consecutiveDays;
}
