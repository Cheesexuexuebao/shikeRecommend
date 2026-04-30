package com.meituan.recommend.modules.recommend.service;

import com.meituan.recommend.modules.recommend.dto.OfflineEvaluationReport;

import java.util.List;

public interface OfflineEvaluationService {

    List<OfflineEvaluationReport> evaluate(String strategy, Integer topK, String mode);
}
