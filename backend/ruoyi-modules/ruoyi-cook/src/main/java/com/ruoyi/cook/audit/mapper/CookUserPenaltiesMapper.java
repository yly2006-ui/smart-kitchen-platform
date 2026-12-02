package com.ruoyi.cook.audit.mapper;

import java.util.List;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.cook.audit.domain.CookUserPenalties;

/**
 * 用户处罚Mapper接口
 * 
 * @author ruoyi
 */
public interface CookUserPenaltiesMapper
{
    /**
     * 查询用户处罚
     * 
     * @param id 主键
     * @return 用户处罚
     */
    public CookUserPenalties selectCookUserPenaltiesById(Long id);

    /**
     * 查询用户处罚列表
     * 
     * @param cookUserPenalties 用户处罚
     * @return 用户处罚集合
     */
    public List<CookUserPenalties> selectCookUserPenaltiesList(CookUserPenalties cookUserPenalties);

    /**
     * 查询用户当前仍生效的最新处罚记录。
     *
     * @param userId 用户ID
     * @param penaltyType 处罚类型
     * @return 最新生效处罚
     */
    public CookUserPenalties selectLatestEffectivePenalty(@Param("userId") Long userId,
            @Param("penaltyType") String penaltyType);

    /**
     * 新增用户处罚
     * 
     * @param cookUserPenalties 用户处罚
     * @return 结果
     */
    public int insertCookUserPenalties(CookUserPenalties cookUserPenalties);

    /**
     * 修改用户处罚
     * 
     * @param cookUserPenalties 用户处罚
     * @return 结果
     */
    public int updateCookUserPenalties(CookUserPenalties cookUserPenalties);

    /**
     * 删除用户处罚
     * 
     * @param id 主键
     * @return 结果
     */
    public int deleteCookUserPenaltiesById(Long id);

    /**
     * 批量删除用户处罚
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCookUserPenaltiesByIds(Long[] ids);
}
