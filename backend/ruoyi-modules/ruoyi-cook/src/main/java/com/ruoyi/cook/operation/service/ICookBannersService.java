package com.ruoyi.cook.operation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.cook.operation.domain.dto.CookBannerAddDTO;
import com.ruoyi.cook.operation.domain.dto.CookBannerUpdateDTO;
import com.ruoyi.cook.operation.domain.vo.CookBannerListVO;
import com.ruoyi.cook.operation.domain.entity.CookBanners;
import java.util.List;

public interface ICookBannersService extends IService<CookBanners>
{
    List<CookBannerListVO> listVOs();

    List<CookBannerListVO> listEnabledVOs();

    void add(CookBannerAddDTO dto);

    void update(CookBannerUpdateDTO dto);

    CookBannerListVO getDetail(Long id);

    void move(Long id, String direction);

    void toggleStatus(Long id, String status);

    void softDelete(Long id);

    void trackExposure(Long id);

    void trackClick(Long id);
}
