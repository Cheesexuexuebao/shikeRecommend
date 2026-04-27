package com.meituan.recommend.modules.recommend.service;

import com.meituan.recommend.modules.recommend.dto.GorseSyncSummary;

import java.util.List;

public interface GorseSyncService {

    List<GorseSyncSummary> syncHistoricalData(String strategy);
}
