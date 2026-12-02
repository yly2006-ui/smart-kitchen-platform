
package com.ruoyi.cook.user.dto;

import lombok.Data;

import java.util.List;

@Data
public class UserInterestsRequest {
    private List<String> interestTags;
}
