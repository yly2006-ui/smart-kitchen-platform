package com.ruoyi.cook.operation.vo;

import java.util.List;
import lombok.Data;
import com.ruoyi.cook.operation.domain.vo.CookBannerListVO;
import com.ruoyi.cook.recipe.domain.vo.CookCategoryGroupVO;
import com.ruoyi.cook.search.domain.vo.CookSearchUserVO;

/**
 * 首页聚合返回对象。
 */
@Data
public class HomeVo
{
    private List<CookBannerListVO> banners;
    private List<CookCategoryGroupVO> categories;
    private List<CookSearchUserVO> recommendedUsers;
    private List<String> hotKeywords;
}
