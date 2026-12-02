package com.ruoyi.cook.recipe.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.cook.recipe.domain.CookCategories;
import com.ruoyi.cook.recipe.mapper.CookCategoriesMapper;
import com.ruoyi.cook.recipe.service.ICookCategoriesService;
import org.springframework.stereotype.Service;

@Service
// 菜谱分类 Service 实现
// 继承 MyBatis-Plus 标准 ServiceImpl，直接使用内置 CRUD，无需额外方法
public class CookCategoriesServiceImpl extends ServiceImpl<CookCategoriesMapper, CookCategories> implements ICookCategoriesService {
}
