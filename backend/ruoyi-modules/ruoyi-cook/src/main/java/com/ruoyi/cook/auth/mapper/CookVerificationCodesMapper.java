package com.ruoyi.cook.auth.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.cook.auth.domain.CookVerificationCodes;

/**
 * 短信验证码Mapper接口
 * 
 * @author ruoyi
 */
public interface CookVerificationCodesMapper extends BaseMapper<CookVerificationCodes>
{
    /**
     * 查询短信验证码
     * 
     * @param id 主键
     * @return 短信验证码
     */
    public CookVerificationCodes selectCookVerificationCodesById(Long id);

    /**
     * 查询短信验证码列表
     * 
     * @param cookVerificationCodes 短信验证码
     * @return 短信验证码集合
     */
    public List<CookVerificationCodes> selectCookVerificationCodesList(CookVerificationCodes cookVerificationCodes);

    /**
     * 新增短信验证码
     * 
     * @param cookVerificationCodes 短信验证码
     * @return 结果
     */
    public int insertCookVerificationCodes(CookVerificationCodes cookVerificationCodes);

    /**
     * 修改短信验证码
     * 
     * @param cookVerificationCodes 短信验证码
     * @return 结果
     */
    public int updateCookVerificationCodes(CookVerificationCodes cookVerificationCodes);

    /**
     * 删除短信验证码
     * 
     * @param id 主键
     * @return 结果
     */
    public int deleteCookVerificationCodesById(Long id);

    /**
     * 批量删除短信验证码
     * 
     * @param ids 需要删除的数据主键集合
     * @return 结果
     */
    public int deleteCookVerificationCodesByIds(Long[] ids);
}
