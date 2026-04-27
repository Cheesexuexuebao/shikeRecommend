package com.meituan.recommend.modules.recommend.dto;

import lombok.Data;

@Data
public class GorseSyncSummary {

    private String strategy;
    private Integer userCount;
    private Integer syncedUserCount;
    private Integer itemCount;
    private Integer syncedItemCount;
    private Integer feedbackCount;
    private Integer syncedFeedbackCount;
}
