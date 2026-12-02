package com.ruoyi.cook.community.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.ruoyi.cook.community.dto.PostAuditRequest;
import com.ruoyi.cook.community.vo.PostAuditVO;

public interface ICookPostAuditService {

    IPage<PostAuditVO> pageAuditPosts(String status, String keyword, Integer pageNum, Integer pageSize);

    PostAuditVO getAuditPostDetail(Long id);

    void approvePost(Long id);

    void blockPost(Long id, PostAuditRequest request);

    void restorePost(Long id);
}