package com.meituan.recommend.modules.recommend.dto;

import lombok.Data;

import java.util.List;

@Data
public class OfflineEvaluationReport {

    private String strategy;
    private String mode;
    private Integer topK;
    private Integer totalUsers;
    private Integer evaluatedUsers;
    private Integer totalProducts;
    private Double precisionAtK;
    private Double recallAtK;
    private Double hitRateAtK;
    private Double ndcgAtK;
    private Double mrrAtK;
    private Double coverageAtK;
    private List<OfflineEvaluationSample> samples;
}
