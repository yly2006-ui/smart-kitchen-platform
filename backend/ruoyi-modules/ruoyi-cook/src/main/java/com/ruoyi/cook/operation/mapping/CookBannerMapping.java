package com.ruoyi.cook.operation.mapping;

import com.ruoyi.cook.operation.domain.dto.CookBannerAddDTO;
import com.ruoyi.cook.operation.domain.dto.CookBannerUpdateDTO;
import com.ruoyi.cook.operation.domain.entity.CookBanners;
import com.ruoyi.cook.operation.domain.vo.CookBannerListVO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapping;
import org.mapstruct.Mapper;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.factory.Mappers;
import java.util.List;

@Mapper
public interface CookBannerMapping
{
    CookBannerMapping INSTANCE = Mappers.getMapper(CookBannerMapping.class);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "exposureCount", ignore = true)
    @Mapping(target = "clickCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    CookBanners addDtoToEntity(CookBannerAddDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "exposureCount", ignore = true)
    @Mapping(target = "clickCount", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "deletedAt", ignore = true)
    CookBanners updateDtoToEntity(CookBannerUpdateDTO dto);

    @Mapping(target = "imageUrl", ignore = true)
    CookBannerListVO entityToListVO(CookBanners entity);

    List<CookBannerListVO> entitiesToListVOs(List<CookBanners> entities);
}
