package com.ruoyi.cook.interaction.service;

import com.ruoyi.cook.interaction.domain.vo.CookMineListVO;

public interface ICookMineService {

    CookMineListVO listLiked(String type);

    CookMineListVO listFavorited(String type);
}
