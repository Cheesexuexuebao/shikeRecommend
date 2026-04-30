package com.meituan.recommend.modules.recommend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.meituan.recommend.modules.behavior.entity.UserBehavior;
import com.meituan.recommend.modules.behavior.service.UserBehaviorService;
import com.meituan.recommend.modules.product.entity.Product;
import com.meituan.recommend.modules.product.service.ProductService;
import com.meituan.recommend.modules.recommend.config.GorseProperties;
import com.meituan.recommend.modules.recommend.constant.RecommendationStrategyConstants;
import com.meituan.recommend.modules.recommend.dto.OfflineEvaluationReport;
import com.meituan.recommend.modules.recommend.dto.OfflineEvaluationSample;
import com.meituan.recommend.modules.recommend.dto.RecommendProductVO;
import com.meituan.recommend.modules.recommend.service.OfflineEvaluationService;
import com.meituan.recommend.modules.recommend.service.RecommendationService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class OfflineEvaluationServiceImpl implements OfflineEvaluationService {

    private static final String MODE_ALL_POSITIVE = "all_positive";
    private static final String MODE_LATEST_POSITIVE = "latest_positive";

    private final UserBehaviorService userBehaviorService;
    private final ProductService productService;
    private final RecommendationService recommendationService;
    private final GorseProperties gorseProperties;

    public OfflineEvaluationServiceImpl(UserBehaviorService userBehaviorService,
                                        ProductService productService,
                                        RecommendationService recommendationService,
                                        GorseProperties gorseProperties) {
        this.userBehaviorService = userBehaviorService;
        this.productService = productService;
        this.recommendationService = recommendationService;
        this.gorseProperties = gorseProperties;
    }

    @Override
    public List<OfflineEvaluationReport> evaluate(String strategy, Integer topK, String mode) {
        int k = normalizeTopK(topK);
        String resolvedMode = normalizeMode(mode);
        List<String> strategies = resolveStrategies(strategy);

        List<UserBehavior> behaviors = userBehaviorService.list(new LambdaQueryWrapper<UserBehavior>()
                .eq(UserBehavior::getItemType, "product")
                .orderByAsc(UserBehavior::getUserId)
                .orderByAsc(UserBehavior::getCreateTime)
                .orderByAsc(UserBehavior::getId));

        Map<Long, List<UserBehavior>> userBehaviorMap = groupBehaviorsByUser(behaviors);
        int totalProducts = countActiveProducts();
        List<OfflineEvaluationReport> reports = new ArrayList<OfflineEvaluationReport>();
        for (String resolvedStrategy : strategies) {
            reports.add(evaluateStrategy(resolvedStrategy, resolvedMode, k, userBehaviorMap, totalProducts));
        }
        return reports;
    }

    private OfflineEvaluationReport evaluateStrategy(String strategy,
                                                     String mode,
                                                     int topK,
                                                     Map<Long, List<UserBehavior>> userBehaviorMap,
                                                     int totalProducts) {
        double precisionSum = 0D;
        double recallSum = 0D;
        double hitRateSum = 0D;
        double ndcgSum = 0D;
        double mrrSum = 0D;
        int evaluatedUsers = 0;
        Set<Long> uniqueRecommendedItems = new LinkedHashSet<Long>();
        List<OfflineEvaluationSample> samples = new ArrayList<OfflineEvaluationSample>();

        for (Map.Entry<Long, List<UserBehavior>> entry : userBehaviorMap.entrySet()) {
            Long userId = entry.getKey();
            List<Long> groundTruth = buildGroundTruth(entry.getValue(), mode);
            if (groundTruth.isEmpty()) {
                continue;
            }

            List<RecommendProductVO> recommendations = recommendationService.getUserRecommendations(userId, topK, strategy);
            List<Long> recommendedItemIds = toItemIdList(recommendations);
            uniqueRecommendedItems.addAll(recommendedItemIds);

            int hitCount = countHits(recommendedItemIds, groundTruth);
            precisionSum += (double) hitCount / topK;
            recallSum += (double) hitCount / groundTruth.size();
            hitRateSum += hitCount > 0 ? 1D : 0D;
            ndcgSum += computeNdcg(recommendedItemIds, groundTruth, topK);
            mrrSum += computeMrr(recommendedItemIds, groundTruth, topK);
            evaluatedUsers++;

            if (samples.size() < 5) {
                OfflineEvaluationSample sample = new OfflineEvaluationSample();
                sample.setUserId(userId);
                sample.setGroundTruthItemIds(groundTruth);
                sample.setRecommendedItemIds(recommendedItemIds);
                sample.setHitCount(hitCount);
                samples.add(sample);
            }
        }

        OfflineEvaluationReport report = new OfflineEvaluationReport();
        report.setStrategy(strategy);
        report.setMode(mode);
        report.setTopK(topK);
        report.setTotalUsers(userBehaviorMap.size());
        report.setEvaluatedUsers(evaluatedUsers);
        report.setTotalProducts(totalProducts);
        report.setPrecisionAtK(safeAverage(precisionSum, evaluatedUsers));
        report.setRecallAtK(safeAverage(recallSum, evaluatedUsers));
        report.setHitRateAtK(safeAverage(hitRateSum, evaluatedUsers));
        report.setNdcgAtK(safeAverage(ndcgSum, evaluatedUsers));
        report.setMrrAtK(safeAverage(mrrSum, evaluatedUsers));
        report.setCoverageAtK(totalProducts == 0 ? 0D : round6((double) uniqueRecommendedItems.size() / totalProducts));
        report.setSamples(samples);
        return report;
    }

    private Map<Long, List<UserBehavior>> groupBehaviorsByUser(List<UserBehavior> behaviors) {
        Map<Long, List<UserBehavior>> behaviorMap = new LinkedHashMap<Long, List<UserBehavior>>();
        for (UserBehavior behavior : behaviors) {
            if (behavior.getUserId() == null || behavior.getItemId() == null) {
                continue;
            }
            List<UserBehavior> userBehaviors = behaviorMap.get(behavior.getUserId());
            if (userBehaviors == null) {
                userBehaviors = new ArrayList<UserBehavior>();
                behaviorMap.put(behavior.getUserId(), userBehaviors);
            }
            userBehaviors.add(behavior);
        }
        for (List<UserBehavior> userBehaviors : behaviorMap.values()) {
            userBehaviors.sort(Comparator.comparing(UserBehavior::getCreateTime, Comparator.nullsLast(Comparator.naturalOrder()))
                    .thenComparing(UserBehavior::getId, Comparator.nullsLast(Comparator.naturalOrder())));
        }
        return behaviorMap;
    }

    private List<Long> buildGroundTruth(List<UserBehavior> behaviors, String mode) {
        if (behaviors == null || behaviors.isEmpty()) {
            return Collections.emptyList();
        }

        if (MODE_LATEST_POSITIVE.equals(mode)) {
            for (int i = behaviors.size() - 1; i >= 0; i--) {
                UserBehavior behavior = behaviors.get(i);
                if (isPositiveBehavior(behavior.getBehaviorType())) {
                    return Collections.singletonList(behavior.getItemId());
                }
            }
            return Collections.emptyList();
        }

        Set<Long> itemIds = new LinkedHashSet<Long>();
        for (UserBehavior behavior : behaviors) {
            if (isPositiveBehavior(behavior.getBehaviorType())) {
                itemIds.add(behavior.getItemId());
            }
        }
        return new ArrayList<Long>(itemIds);
    }

    private boolean isPositiveBehavior(String behaviorType) {
        return StringUtils.equalsAnyIgnoreCase(behaviorType, "buy", "cart", "like");
    }

    private List<Long> toItemIdList(List<RecommendProductVO> recommendations) {
        List<Long> itemIds = new ArrayList<Long>();
        if (recommendations == null) {
            return itemIds;
        }
        for (RecommendProductVO recommendation : recommendations) {
            if (recommendation != null && recommendation.getId() != null) {
                itemIds.add(recommendation.getId());
            }
        }
        return itemIds;
    }

    private int countHits(List<Long> recommendedItems, List<Long> groundTruth) {
        int hits = 0;
        Set<Long> groundTruthSet = new LinkedHashSet<Long>(groundTruth);
        for (Long itemId : recommendedItems) {
            if (groundTruthSet.contains(itemId)) {
                hits++;
            }
        }
        return hits;
    }

    private double computeNdcg(List<Long> recommendedItems, List<Long> groundTruth, int topK) {
        Set<Long> groundTruthSet = new LinkedHashSet<Long>(groundTruth);
        double dcg = 0D;
        for (int i = 0; i < recommendedItems.size() && i < topK; i++) {
            if (groundTruthSet.contains(recommendedItems.get(i))) {
                dcg += 1D / log2(i + 2);
            }
        }

        double idcg = 0D;
        int idealCount = Math.min(groundTruthSet.size(), topK);
        for (int i = 0; i < idealCount; i++) {
            idcg += 1D / log2(i + 2);
        }
        if (idcg == 0D) {
            return 0D;
        }
        return dcg / idcg;
    }

    private double computeMrr(List<Long> recommendedItems, List<Long> groundTruth, int topK) {
        Set<Long> groundTruthSet = new LinkedHashSet<Long>(groundTruth);
        for (int i = 0; i < recommendedItems.size() && i < topK; i++) {
            if (groundTruthSet.contains(recommendedItems.get(i))) {
                return 1D / (i + 1);
            }
        }
        return 0D;
    }

    private double log2(int value) {
        return Math.log(value) / Math.log(2D);
    }

    private int countActiveProducts() {
        return Math.toIntExact(productService.count(new LambdaQueryWrapper<Product>().eq(Product::getStatus, 1)));
    }

    private int normalizeTopK(Integer topK) {
        if (topK == null || topK <= 0) {
            return 10;
        }
        return Math.min(topK, 50);
    }

    private String normalizeMode(String mode) {
        if (MODE_LATEST_POSITIVE.equalsIgnoreCase(mode)) {
            return MODE_LATEST_POSITIVE;
        }
        return MODE_ALL_POSITIVE;
    }

    private List<String> resolveStrategies(String strategy) {
        String resolved = StringUtils.defaultIfBlank(strategy, RecommendationStrategyConstants.ALL);
        if (RecommendationStrategyConstants.ALL.equalsIgnoreCase(resolved)) {
            return gorseProperties.getAvailableStrategies();
        }
        if (RecommendationStrategyConstants.LLM.equalsIgnoreCase(resolved)) {
            return Collections.singletonList(RecommendationStrategyConstants.LLM);
        }
        return Collections.singletonList(RecommendationStrategyConstants.CLASSIC);
    }

    private double safeAverage(double value, int divisor) {
        if (divisor <= 0) {
            return 0D;
        }
        return round6(value / divisor);
    }

    private double round6(double value) {
        return Math.round(value * 1000000D) / 1000000D;
    }
}
