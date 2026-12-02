
package com.ruoyi.cook.checkin.dto;

import lombok.Data;

import java.util.List;

@Data
public class CheckinRequest {
    private Long recipeId;
    private List<Long> mediaIds;
    private String note;
}
