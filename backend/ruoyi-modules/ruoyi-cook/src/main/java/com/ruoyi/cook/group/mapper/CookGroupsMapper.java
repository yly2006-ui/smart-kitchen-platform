package com.ruoyi.cook.group.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.cook.group.domain.CookGroups;
import com.ruoyi.cook.message.vo.GroupDetailVo;

/**
 * 菜谱群组 Mapper。
 */
public interface CookGroupsMapper extends BaseMapper<CookGroups>
{
    /**
     * 查询群组详情，包含关联信息。
     */
    GroupDetailVo selectGroupDetailById(@Param("groupId") Long groupId);
}
