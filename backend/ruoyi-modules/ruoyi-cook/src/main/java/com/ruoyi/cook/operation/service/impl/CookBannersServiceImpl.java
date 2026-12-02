package com.ruoyi.cook.operation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.cook.media.domain.CookMediaAssets;
import com.ruoyi.cook.media.mapper.CookMediaAssetsMapper;
import com.ruoyi.cook.operation.domain.dto.CookBannerAddDTO;
import com.ruoyi.cook.operation.domain.dto.CookBannerUpdateDTO;
import com.ruoyi.cook.operation.domain.entity.CookBanners;
import com.ruoyi.cook.operation.domain.vo.CookBannerListVO;
import com.ruoyi.cook.operation.mapper.CookBannersMapper;
import com.ruoyi.cook.operation.mapping.CookBannerMapping;
import com.ruoyi.cook.operation.service.ICookBannersService;
import com.ruoyi.cook.recipe.domain.CookCategories;
import com.ruoyi.cook.recipe.domain.CookRecipeVersions;
import com.ruoyi.cook.recipe.mapper.CookCategoriesMapper;
import com.ruoyi.cook.recipe.mapper.CookRecipeVersionsMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CookBannersServiceImpl extends ServiceImpl<CookBannersMapper, CookBanners> implements ICookBannersService
{
    @Autowired
    private CookMediaAssetsMapper mediaAssetsMapper;

    @Autowired
    private CookRecipeVersionsMapper recipeVersionsMapper;

    @Autowired
    private CookCategoriesMapper categoriesMapper;

    @Override
    public List<CookBannerListVO> listVOs()
    {
        List<CookBanners> banners = list(new LambdaQueryWrapper<CookBanners>()
                .isNull(CookBanners::getDeletedAt)
                .orderByAsc(CookBanners::getSortNo));
        return toVOs(banners);
    }

    @Override
    public List<CookBannerListVO> listEnabledVOs()
    {
        Date now = new Date();
        List<CookBanners> banners = list(new LambdaQueryWrapper<CookBanners>()
                .isNull(CookBanners::getDeletedAt)
                .eq(CookBanners::getStatus, "online")
                .and(w -> w.isNull(CookBanners::getStartAt).or().le(CookBanners::getStartAt, now))
                .and(w -> w.isNull(CookBanners::getEndAt).or().ge(CookBanners::getEndAt, now))
                .orderByAsc(CookBanners::getSortNo));
        return toVOs(banners);
    }

    private List<CookBannerListVO> toVOs(List<CookBanners> banners)
    {
        Set<Long> mediaIds = banners.stream()
                .map(CookBanners::getImageMediaId)
                .filter(Objects::nonNull)
                .collect(Collectors.toSet());
        Map<Long, String> urlMap = mediaIds.isEmpty() ? Map.of() :
                mediaAssetsMapper.selectBatchIds(mediaIds).stream()
                        .collect(Collectors.toMap(CookMediaAssets::getId, CookMediaAssets::getUrl));
        List<CookBannerListVO> vos = CookBannerMapping.INSTANCE.entitiesToListVOs(banners);
        for (int i = 0; i < banners.size(); i++)
        {
            Long mediaId = banners.get(i).getImageMediaId();
            if (mediaId != null)
            {
                vos.get(i).setImageUrl(urlMap.get(mediaId));
            }
        }
        resolveJumpNames(banners, vos);
        return vos;
    }

    @Override
    @Transactional
    public synchronized void add(CookBannerAddDTO dto)
    {
        long count = count(new LambdaQueryWrapper<CookBanners>().isNull(CookBanners::getDeletedAt));
        if (count >= 8)
        {
            throw new ServiceException("轮播图最多只能存在8张");
        }
        if (dto.getSortNo() != null)
        {
            boolean exists = baseMapper.exists(new LambdaQueryWrapper<CookBanners>()
                    .eq(CookBanners::getSortNo, dto.getSortNo())
                    .isNull(CookBanners::getDeletedAt));
            if (exists)
            {
                CookBanners maxSort = lambdaQuery().isNull(CookBanners::getDeletedAt)
                        .orderByDesc(CookBanners::getSortNo).last("LIMIT 1").one();
                if (maxSort != null && maxSort.getSortNo() >= 8)
                {
                    throw new ServiceException("排序号已满，无法在该位置插入");
                }
                baseMapper.update(null, new LambdaUpdateWrapper<CookBanners>()
                        .ge(CookBanners::getSortNo, dto.getSortNo())
                        .setSql("sort_no = sort_no + 1"));
            }
        }
        save(CookBannerMapping.INSTANCE.addDtoToEntity(dto));
    }

    @Override
    @Transactional
    public void update(CookBannerUpdateDTO dto)
    {
        CookBanners exist = lambdaQuery().eq(CookBanners::getId, dto.getId())
                .isNull(CookBanners::getDeletedAt).one();
        if (exist == null)
        {
            throw new ServiceException("轮播图不存在");
        }
        if (dto.getSortNo() != null && !exist.getSortNo().equals(dto.getSortNo()))
        {
            Integer oldSort = exist.getSortNo();
            Integer newSort = dto.getSortNo();
            if (newSort < oldSort)
            {
                // 上移：新旧之间的记录 +1 腾位
                baseMapper.update(null, new LambdaUpdateWrapper<CookBanners>()
                        .ge(CookBanners::getSortNo, newSort)
                        .lt(CookBanners::getSortNo, oldSort)
                        .ne(CookBanners::getId, dto.getId())
                        .isNull(CookBanners::getDeletedAt)
                        .setSql("sort_no = sort_no + 1"));
            }
            else
            {
                // 下移：新旧之间的记录 -1 填补空缺
                baseMapper.update(null, new LambdaUpdateWrapper<CookBanners>()
                        .gt(CookBanners::getSortNo, oldSort)
                        .le(CookBanners::getSortNo, newSort)
                        .ne(CookBanners::getId, dto.getId())
                        .isNull(CookBanners::getDeletedAt)
                        .setSql("sort_no = sort_no - 1"));
            }
        }
        CookBanners entity = CookBannerMapping.INSTANCE.updateDtoToEntity(dto);
        updateById(entity);
    }

    @Override
    public CookBannerListVO getDetail(Long id)
    {
        CookBanners entity = lambdaQuery().eq(CookBanners::getId, id)
                .isNull(CookBanners::getDeletedAt).one();
        if (entity == null)
        {
            throw new ServiceException("轮播图不存在");
        }
        CookBannerListVO vo = CookBannerMapping.INSTANCE.entityToListVO(entity);
        vo.setImageMediaId(entity.getImageMediaId());
        if (entity.getImageMediaId() != null)
        {
            CookMediaAssets media = mediaAssetsMapper.selectById(entity.getImageMediaId());
            if (media != null)
            {
                vo.setImageUrl(media.getUrl());
            }
        }
        resolveJumpName(entity, vo);
        return vo;
    }

    private void resolveJumpName(CookBanners banner, CookBannerListVO vo)
    {
        resolveJumpNames(List.of(banner), List.of(vo));
    }

    private void resolveJumpNames(List<CookBanners> banners, List<CookBannerListVO> vos)
    {
        Set<Long> recipeIds = new HashSet<>();
        Map<Integer, Long> recipeIdx = new HashMap<>();
        Set<Long> categoryIds = new HashSet<>();
        Map<Integer, Long> categoryIdx = new HashMap<>();

        for (int i = 0; i < banners.size(); i++)
        {
            CookBanners b = banners.get(i);
            String target = b.getJumpTarget();
            if (target == null) continue;
            try
            {
                switch (b.getJumpType())
                {
                    case "recipe" -> { Long id = Long.valueOf(target); recipeIds.add(id); recipeIdx.put(i, id); }
                    case "category" -> { Long id = Long.valueOf(target); categoryIds.add(id); categoryIdx.put(i, id); }
                }
            }
            catch (NumberFormatException ignored) {}
        }

        // Batch resolve recipe names (latest version title)
        if (!recipeIds.isEmpty())
        {
            List<Map<String, Object>> rows = recipeVersionsMapper.selectMaps(
                    new QueryWrapper<CookRecipeVersions>()
                            .select("recipe_id", "title")
                            .in("recipe_id", recipeIds)
                            .orderByDesc("version_no"));
            Map<Long, String> nameMap = new HashMap<>();
            rows.forEach(row -> nameMap.putIfAbsent(
                    ((Number) row.get("recipe_id")).longValue(),
                    (String) row.get("title")));
            recipeIdx.forEach((idx, rid) -> vos.get(idx).setJumpName(nameMap.get(rid)));
        }

        // Batch resolve category names
        if (!categoryIds.isEmpty())
        {
            Map<Long, String> nameMap = categoriesMapper.selectBatchIds(categoryIds).stream()
                    .collect(Collectors.toMap(CookCategories::getId, CookCategories::getName));
            categoryIdx.forEach((idx, cid) -> vos.get(idx).setJumpName(nameMap.get(cid)));
        }

        // Simple types
        for (int i = 0; i < banners.size(); i++)
        {
            if (vos.get(i).getJumpName() != null) continue;
            String type = banners.get(i).getJumpType();
            String target = banners.get(i).getJumpTarget();
            if (target == null) continue;
            switch (type)
            {
                case "ai" -> vos.get(i).setJumpName("AI营养师");
                case "community" -> vos.get(i).setJumpName("社区广场");
                default -> vos.get(i).setJumpName(target);
            }
        }
    }

    @Override
    public void move(Long id, String direction)
    {
        CookBanners current = lambdaQuery().eq(CookBanners::getId, id)
                .isNull(CookBanners::getDeletedAt).one();
        if (current == null)
        {
            throw new ServiceException("轮播图不存在");
        }

        LambdaQueryWrapper<CookBanners> wrapper = new LambdaQueryWrapper<CookBanners>().isNull(CookBanners::getDeletedAt);
        boolean up = "up".equals(direction);
        if (up)
        {
            wrapper.lt(CookBanners::getSortNo, current.getSortNo())
                   .orderByDesc(CookBanners::getSortNo)
                   .last("LIMIT 1");
        }
        else
        {
            wrapper.gt(CookBanners::getSortNo, current.getSortNo())
                   .orderByAsc(CookBanners::getSortNo)
                   .last("LIMIT 1");
        }
        CookBanners adjacent = getOne(wrapper);
        if (adjacent == null)
        {
            throw new ServiceException(up ? "已是第一位，无法上移" : "已是最后一位，无法下移");
        }

        Integer temp = current.getSortNo();
        current.setSortNo(adjacent.getSortNo());
        adjacent.setSortNo(temp);

        updateById(current);
        updateById(adjacent);
    }

    @Override
    public void toggleStatus(Long id, String status)
    {
        if (!"offline".equals(status) && !"online".equals(status))
        {
            throw new ServiceException("状态值无效，仅支持 offline-下架 online-上架");
        }
        CookBanners banner = lambdaQuery().eq(CookBanners::getId, id)
                .isNull(CookBanners::getDeletedAt).one();
        if (banner == null)
        {
            throw new ServiceException("轮播图不存在");
        }
        banner.setStatus(status);
        updateById(banner);
    }

    @Override
    @Transactional
    public void softDelete(Long id)
    {
        CookBanners entity = lambdaQuery().eq(CookBanners::getId, id)
                .isNull(CookBanners::getDeletedAt).one();
        if (entity == null)
        {
            throw new ServiceException("轮播图不存在");
        }
        entity.setDeletedAt(new Date());
        updateById(entity);

        // 删除后剩余 banner 按 sortNo 重新排序填补空缺
        List<CookBanners> remaining = lambdaQuery()
                .isNull(CookBanners::getDeletedAt)
                .orderByAsc(CookBanners::getSortNo)
                .list();
        for (int i = 0; i < remaining.size(); i++)
        {
            remaining.get(i).setSortNo(i + 1);
        }
        updateBatchById(remaining);
    }

    @Override
    public void trackExposure(Long id)
    {
        baseMapper.update(null, new LambdaUpdateWrapper<CookBanners>()
                .eq(CookBanners::getId, id)
                .setSql("exposure_count = exposure_count + 1"));
    }

    @Override
    public void trackClick(Long id)
    {
        baseMapper.update(null, new LambdaUpdateWrapper<CookBanners>()
                .eq(CookBanners::getId, id)
                .setSql("click_count = click_count + 1"));
    }
}
