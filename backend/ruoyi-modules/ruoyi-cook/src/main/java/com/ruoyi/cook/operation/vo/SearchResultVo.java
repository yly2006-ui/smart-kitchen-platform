package com.ruoyi.cook.operation.vo;

import java.util.List;
import lombok.Data;
import com.ruoyi.cook.common.domain.vo.PageVo;
import com.ruoyi.cook.search.domain.vo.CookSearchRecipeVO;
import com.ruoyi.cook.search.domain.vo.CookSearchUserVO;

/**
 * 搜索聚合结果。
 */
@Data
public class SearchResultVo
{
    private String keyword;
    private PageVo<CookSearchRecipeVO> recipes;
    private List<CookSearchUserVO> users;
    private List<String> hotKeywords;
}
