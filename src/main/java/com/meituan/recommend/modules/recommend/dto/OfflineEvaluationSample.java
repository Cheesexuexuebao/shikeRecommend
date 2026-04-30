package com.meituan.recommend.modules.recommend.dto;

import lombok.Data;

import java.util.List;

@Data
public class OfflineEvaluationSample {

    private Long userId;
    private List<Long> groundTruthItemIds;
    private List<Long> recommendedItemIds;
    private Integer hitCount;
}
