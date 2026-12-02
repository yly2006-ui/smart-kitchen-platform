package com.ruoyi.cook.checkin.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.cook.checkin.domain.CookCheckins;

/**
 * 打卡记录Mapper接口
 * 
 * @author ruoyi
 */
public interface CookCheckinsMapper extends BaseMapper<CookCheckins>
{
    /**
     * 查询打卡记录
     * 
     * @param id 主键
     * @return 打卡记录
     */
    public CookCheckins selectCookCheckinsById(Long id);

    /**
     * 查询打卡记录列表
     * 
     * @param cookCheckins 打卡记录
     * @return 打卡记录集合
     */
    public List<CookCheckins> selectCookCheckinsList(CookCheckins cookCheckins);

    /**
     * 新增打卡记录
     * 
     * @param cookCheckins 打卡记录
     * @return 结果
     */
    public int insertCookCheckins(CookCheckins cookCheckins);

    /**
     * 修改打卡记录
     * 
     * @param cookCheckins 打卡记录
     * @return 结果
     */
    public int updateCookCheckins(CookCheckins cookCheckins);

    /**
     * 删除打卡记录
     * 
     * @param id 主键
     * @return 结果
     */
    public int deleteCookCheckinsById(Long id);

    /**
     * 批量删除打卡记录
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCookCheckinsByIds(Long[] ids);
}
