package com.ruoyi.cook.recipe.mapping;

import com.ruoyi.cook.recipe.domain.CookCategories;
import com.ruoyi.cook.recipe.domain.vo.AdminCategoryVO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

// CookCategories 实体 → AdminCategoryVO 管理后台分类展示
@Mapper
public interface CookCategoryMapping {

    CookCategoryMapping INSTANCE = Mappers.getMapper(CookCategoryMapping.class);

    AdminCategoryVO toVO(CookCategories entity);
}
