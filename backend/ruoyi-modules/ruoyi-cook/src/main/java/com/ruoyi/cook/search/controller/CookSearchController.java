package com.ruoyi.cook.search.controller;

import com.ruoyi.common.core.domain.R;
import com.ruoyi.cook.search.domain.vo.CookSearchVO;
import com.ruoyi.cook.search.service.ICookSearchService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 搜索控制器 — 提供全局搜索入口
 * keyword 为空返回热搜；否则搜菜谱 + 达人
 */
@Tag(name = "搜索")
@Validated
@RestController
@RequestMapping("/api/v1/search")
public class CookSearchController {

    @Autowired
    private ICookSearchService cookSearchService;

    /**
     * 全局搜索
     * keyword 为空返回推荐菜谱/达人；keyword 非空搜索菜谱（标题+食材）和达人
     * keyword 匹配分类名时自动转为分类过滤，否则按文本搜索
     *
     * @param keyword  搜索关键词或分类中文名（不传时返回推荐内容）
     * @param pageNum  页码，默认 1
     * @param pageSize 每页条数，默认 20
     * @return 聚合搜索结果（菜谱分页 + 达人分页）
     */
    @Operation(summary = "全局搜索", description = "不传keyword返回推荐菜谱和达人；传keyword按文本搜索或分类过滤")
    @GetMapping
    public R search(
            @Parameter(description = "搜索关键词（不传时返回推荐内容）") @RequestParam(required = false) String keyword,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") Integer pageNum,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") Integer pageSize) {
        CookSearchVO vo = cookSearchService.search(keyword, pageNum, pageSize);
        return R.ok(vo);
    }
}
