package com.meituan.recommend.modules.recommend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

@Data
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GorseFeedbackRequest {

    private String FeedbackType;
    private String UserId;
    private String ItemId;
    private Double Value;
    private String Timestamp;
    private String Comment;
}
