package com.ruoyi.cook.audit.mapper;

import java.util.List;
import com.ruoyi.cook.audit.domain.CookAdminOperationLogs;

/**
 * 后台操作日志Mapper接口
 * 
 * @author ruoyi
 */
public interface CookAdminOperationLogsMapper
{
    /**
     * 查询后台操作日志
     * 
     * @param id 主键
     * @return 后台操作日志
     */
    public CookAdminOperationLogs selectCookAdminOperationLogsById(Long id);

    /**
     * 查询后台操作日志列表
     * 
     * @param cookAdminOperationLogs 后台操作日志
     * @return 后台操作日志集合
     */
    public List<CookAdminOperationLogs> selectCookAdminOperationLogsList(CookAdminOperationLogs cookAdminOperationLogs);

    /**
     * 新增后台操作日志
     * 
     * @param cookAdminOperationLogs 后台操作日志
     * @return 结果
     */
    public int insertCookAdminOperationLogs(CookAdminOperationLogs cookAdminOperationLogs);

    /**
     * 修改后台操作日志
     * 
     * @param cookAdminOperationLogs 后台操作日志
     * @return 结果
     */
    public int updateCookAdminOperationLogs(CookAdminOperationLogs cookAdminOperationLogs);

    /**
     * 删除后台操作日志
     * 
     * @param id 主键
     * @return 结果
     */
    public int deleteCookAdminOperationLogsById(Long id);

    /**
     * 批量删除后台操作日志
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCookAdminOperationLogsByIds(Long[] ids);
}
