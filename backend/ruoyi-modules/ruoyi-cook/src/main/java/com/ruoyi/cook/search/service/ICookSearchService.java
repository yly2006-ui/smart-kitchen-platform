package com.ruoyi.cook.search.service;

import com.ruoyi.cook.search.domain.vo.CookSearchVO;

/**
 * 搜索服务接口
 * 提供全局搜索能力（菜谱 + 达人），keyword 为空时返回热搜
 */
public interface ICookSearchService {

    /**
     * 全局搜索
     * keyword 匹配分类名时转为分类过滤，否则按文本搜索菜谱+达人
     *
     * @param keyword  搜索关键词或分类中文名（可选），为空返回热搜
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 聚合搜索结果，包含菜谱分页和达人分页
     */
    CookSearchVO search(String keyword, Integer pageNum, Integer pageSize);
}
