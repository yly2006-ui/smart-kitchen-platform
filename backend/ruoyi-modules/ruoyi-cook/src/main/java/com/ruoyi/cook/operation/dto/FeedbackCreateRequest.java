
package com.ruoyi.cook.operation.dto;

import lombok.Data;

import java.util.List;

@Data
public class FeedbackCreateRequest {
    private String type;
    private String content;
    private List<String> mediaIds;
    private String contact;
}
