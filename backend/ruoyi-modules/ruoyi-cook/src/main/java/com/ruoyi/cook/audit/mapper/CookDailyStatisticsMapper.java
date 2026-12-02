package com.ruoyi.cook.audit.mapper;

import java.util.List;
import com.ruoyi.cook.audit.domain.CookDailyStatistics;

/**
 * 每日统计Mapper接口
 * 
 * @author ruoyi
 */
public interface CookDailyStatisticsMapper
{
    /**
     * 查询每日统计
     * 
     * @param id 主键
     * @return 每日统计
     */
    public CookDailyStatistics selectCookDailyStatisticsById(Long id);

    /**
     * 查询每日统计列表
     * 
     * @param cookDailyStatistics 每日统计
     * @return 每日统计集合
     */
    public List<CookDailyStatistics> selectCookDailyStatisticsList(CookDailyStatistics cookDailyStatistics);

    /**
     * 新增每日统计
     * 
     * @param cookDailyStatistics 每日统计
     * @return 结果
     */
    public int insertCookDailyStatistics(CookDailyStatistics cookDailyStatistics);

    /**
     * 修改每日统计
     * 
     * @param cookDailyStatistics 每日统计
     * @return 结果
     */
    public int updateCookDailyStatistics(CookDailyStatistics cookDailyStatistics);

    /**
     * 删除每日统计
     * 
     * @param id 主键
     * @return 结果
     */
    public int deleteCookDailyStatisticsById(Long id);

    /**
     * 批量删除每日统计
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCookDailyStatisticsByIds(Long[] ids);
}
