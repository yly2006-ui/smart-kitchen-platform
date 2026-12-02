package com.ruoyi.cook.operation.enums;

import java.time.LocalDateTime;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.common.core.utils.StringUtils;

/**
 * 管理端用户处罚固定时长。
 */
public enum PenaltyDurationType
{
    SEVEN_DAYS(7, "7天"),
    THIRTY_DAYS(30, "30天"),
    NINETY_DAYS(90, "90天"),
    PERMANENT(null, "永久");

    private final Integer days;
    private final String label;

    PenaltyDurationType(Integer days, String label)
    {
        this.days = days;
        this.label = label;
    }

    public LocalDateTime resolveEndAt(LocalDateTime startAt)
    {
        return days == null ? null : startAt.plusDays(days);
    }

    public String getLabel()
    {
        return label;
    }

    public static PenaltyDurationType parse(String value)
    {
        if (StringUtils.isBlank(value))
        {
            throw new ServiceException("处罚时长不能为空");
        }
        for (PenaltyDurationType type : values())
        {
            if (type.name().equals(value.trim()))
            {
                return type;
            }
        }
        throw new ServiceException("处罚时长值无效，仅支持 SEVEN_DAYS/THIRTY_DAYS/NINETY_DAYS/PERMANENT");
    }
}
