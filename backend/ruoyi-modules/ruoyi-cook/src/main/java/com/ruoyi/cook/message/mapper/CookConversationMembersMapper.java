package com.ruoyi.cook.message.mapper;

import java.util.List;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import com.ruoyi.cook.message.domain.CookConversationMembers;
import com.ruoyi.cook.message.vo.GroupMemberVo;

/**
 * 会话成员 Mapper。
 */
public interface CookConversationMembersMapper extends BaseMapper<CookConversationMembers>
{
    /**
     * 查询群组成员列表，包含角色和用户信息。
     */
    List<GroupMemberVo> selectGroupMembers(@Param("conversationId") Long conversationId);
}
