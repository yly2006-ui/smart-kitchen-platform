package com.ruoyi.cook.common.domain.vo;

import lombok.Data;
import lombok.NoArgsConstructor;
import java.util.List;

@Data
@NoArgsConstructor
public class PageVo<T>
{
    private long page;
    private long pageSize;
    private long total;
    private List<T> items;
    private long totalUnreadCount;
    private Object stats;

    public PageVo(long page, long pageSize, long total, List<T> items)
    {
        this.page = page;
        this.pageSize = pageSize;
        this.total = total;
        this.items = items;
    }
}
