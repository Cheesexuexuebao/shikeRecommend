package com.meituan.recommend.modules.recommend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.meituan.recommend.common.exception.BusinessException;
import com.meituan.recommend.modules.behavior.entity.UserBehavior;
import com.meituan.recommend.modules.behavior.service.UserBehaviorService;
import com.meituan.recommend.modules.merchant.entity.Merchant;
import com.meituan.recommend.modules.merchant.service.MerchantService;
import com.meituan.recommend.modules.product.entity.Product;
import com.meituan.recommend.modules.product.service.ProductService;
import com.meituan.recommend.modules.recommend.client.GorseClient;
import com.meituan.recommend.modules.recommend.config.GorseProperties;
import com.meituan.recommend.modules.recommend.constant.RecommendationStrategyConstants;
import com.meituan.recommend.modules.recommend.dto.GorseFeedbackRequest;
import com.meituan.recommend.modules.recommend.dto.GorseItemRequest;
import com.meituan.recommend.modules.recommend.dto.GorseSyncSummary;
import com.meituan.recommend.modules.recommend.dto.GorseUserRequest;
import com.meituan.recommend.modules.recommend.service.GorseSyncService;
import com.meituan.recommend.modules.user.entity.User;
import com.meituan.recommend.modules.user.service.UserService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class GorseSyncServiceImpl implements GorseSyncService {

    private static final int USER_BATCH_SIZE = 200;
    private static final int ITEM_BATCH_SIZE = 200;
    private static final int FEEDBACK_BATCH_SIZE = 500;
    private static final String GORSE_USER_PREFIX = "u";
    private static final String GORSE_ITEM_PREFIX = "sku_";
    private static final ZoneId ZONE_ID = ZoneId.of("Asia/Shanghai");
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ISO_OFFSET_DATE_TIME;

    private final UserService userService;
    private final ProductService productService;
    private final MerchantService merchantService;
    private final UserBehaviorService userBehaviorService;
    private final GorseClient gorseClient;
    private final GorseProperties gorseProperties;

    public GorseSyncServiceImpl(UserService userService,
                                ProductService productService,
                                MerchantService merchantService,
                                UserBehaviorService userBehaviorService,
                                GorseClient gorseClient,
                                GorseProperties gorseProperties) {
        this.userService = userService;
        this.productService = productService;
        this.merchantService = merchantService;
        this.userBehaviorService = userBehaviorService;
        this.gorseClient = gorseClient;
        this.gorseProperties = gorseProperties;
    }

    @Override
    public List<GorseSyncSummary> syncHistoricalData(String strategy) {
        List<User> users = userService.list(new LambdaQueryWrapper<User>().orderByAsc(User::getId));
        List<Product> products = productService.list(new LambdaQueryWrapper<Product>().orderByAsc(Product::getId));
        List<UserBehavior> behaviors = userBehaviorService.list(new LambdaQueryWrapper<UserBehavior>().orderByAsc(UserBehavior::getId));

        Map<Long, Merchant> merchantMap = loadMerchantMap(products);
        List<GorseUserRequest> gorseUsers = buildUsers(users);
        List<GorseItemRequest> gorseItems = buildItems(products, merchantMap);
        List<GorseFeedbackRequest> gorseFeedbacks = buildFeedbacks(behaviors);

        List<GorseSyncSummary> summaries = new ArrayList<GorseSyncSummary>();
        for (String resolvedStrategy : resolveStrategies(strategy)) {
            int syncedUsers = syncInBatches(gorseUsers, USER_BATCH_SIZE, new BatchWriter<GorseUserRequest>() {
                @Override
                public int write(List<GorseUserRequest> batch) {
                    return gorseClient.insertUsers(resolvedStrategy, batch);
                }
            });
            int syncedItems = syncInBatches(gorseItems, ITEM_BATCH_SIZE, new BatchWriter<GorseItemRequest>() {
                @Override
                public int write(List<GorseItemRequest> batch) {
                    return gorseClient.insertItems(resolvedStrategy, batch);
                }
            });
            int syncedFeedbacks = syncInBatches(gorseFeedbacks, FEEDBACK_BATCH_SIZE, new BatchWriter<GorseFeedbackRequest>() {
                @Override
                public int write(List<GorseFeedbackRequest> batch) {
                    return gorseClient.overwriteFeedbacks(resolvedStrategy, batch);
                }
            });

            GorseSyncSummary summary = new GorseSyncSummary();
            summary.setStrategy(resolvedStrategy);
            summary.setUserCount(users.size());
            summary.setSyncedUserCount(syncedUsers);
            summary.setItemCount(products.size());
            summary.setSyncedItemCount(syncedItems);
            summary.setFeedbackCount(behaviors.size());
            summary.setSyncedFeedbackCount(syncedFeedbacks);
            summaries.add(summary);
        }
        return summaries;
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

    private Map<Long, Merchant> loadMerchantMap(List<Product> products) {
        Set<Long> merchantIds = new LinkedHashSet<Long>();
        for (Product product : products) {
            if (product.getMerchantId() != null) {
                merchantIds.add(product.getMerchantId());
            }
        }
        if (merchantIds.isEmpty()) {
            return Collections.emptyMap();
        }

        List<Merchant> merchants = merchantService.listByIds(new ArrayList<Long>(merchantIds));
        Map<Long, Merchant> merchantMap = new LinkedHashMap<Long, Merchant>();
        for (Merchant merchant : merchants) {
            merchantMap.put(merchant.getId(), merchant);
        }
        return merchantMap;
    }

    private List<GorseUserRequest> buildUsers(List<User> users) {
        List<GorseUserRequest> requests = new ArrayList<GorseUserRequest>();
        for (User user : users) {
            GorseUserRequest request = new GorseUserRequest();
            request.setUserId(buildGorseUserId(user.getId()));
            request.setLabels(buildUserLabels(user));
            request.setComment(StringUtils.defaultString(user.getNickname(), user.getUsername()));
            requests.add(request);
        }
        return requests;
    }

    private List<GorseItemRequest> buildItems(List<Product> products, Map<Long, Merchant> merchantMap) {
        List<GorseItemRequest> requests = new ArrayList<GorseItemRequest>();
        for (Product product : products) {
            Merchant merchant = merchantMap.get(product.getMerchantId());
            GorseItemRequest request = new GorseItemRequest();
            request.setItemId(buildGorseItemId(product.getId()));
            request.setIsHidden(product.getStatus() != null && product.getStatus() == 0);
            request.setCategories(buildCategories(product));
            request.setTimestamp(formatDateTime(product.getCreateTime()));
            request.setLabels(buildItemLabels(product, merchant));
            request.setComment(buildItemComment(product, merchant));
            requests.add(request);
        }
        return requests;
    }

    private List<GorseFeedbackRequest> buildFeedbacks(List<UserBehavior> behaviors) {
        List<GorseFeedbackRequest> requests = new ArrayList<GorseFeedbackRequest>();
        for (UserBehavior behavior : behaviors) {
            if (behavior.getUserId() == null || behavior.getItemId() == null || StringUtils.isBlank(behavior.getBehaviorType())) {
                continue;
            }

            GorseFeedbackRequest request = new GorseFeedbackRequest();
            request.setFeedbackType(behavior.getBehaviorType());
            request.setUserId(buildGorseUserId(behavior.getUserId()));
            request.setItemId(buildGorseItemId(behavior.getItemId()));
            request.setValue(1D);
            request.setTimestamp(formatDateTime(behavior.getCreateTime()));
            request.setComment(StringUtils.defaultString(behavior.getSource()));
            requests.add(request);
        }
        return requests;
    }

    private Map<String, Object> buildUserLabels(User user) {
        Map<String, Object> labels = new LinkedHashMap<String, Object>();
        labels.put("username", StringUtils.defaultString(user.getUsername()));
        labels.put("nickname", StringUtils.defaultString(user.getNickname()));
        labels.put("phone", StringUtils.defaultString(user.getPhone()));
        labels.put("status", user.getStatus() == null ? "" : String.valueOf(user.getStatus()));
        return labels;
    }

    private List<String> buildCategories(Product product) {
        if (StringUtils.isBlank(product.getCategory())) {
            return Collections.emptyList();
        }
        return Collections.singletonList(product.getCategory());
    }

    private Map<String, Object> buildItemLabels(Product product, Merchant merchant) {
        Map<String, Object> labels = new LinkedHashMap<String, Object>();
        labels.put("name", StringUtils.defaultString(product.getName()));
        labels.put("category", StringUtils.defaultString(product.getCategory()));
        labels.put("merchantId", product.getMerchantId() == null ? "" : String.valueOf(product.getMerchantId()));
        labels.put("merchantName", merchant == null ? "" : StringUtils.defaultString(merchant.getName()));
        labels.put("price", formatPrice(product.getPrice()));
        labels.put("sales", product.getSales() == null ? "" : String.valueOf(product.getSales()));
        labels.put("imageUrl", StringUtils.defaultString(product.getImageUrl()));
        labels.put("priceBucket", buildPriceBucket(product.getPrice()));
        labels.put("sceneTags", buildSceneTags(product));
        return labels;
    }

    private String buildItemComment(Product product, Merchant merchant) {
        StringBuilder builder = new StringBuilder();
        builder.append(StringUtils.defaultString(product.getName()));
        if (merchant != null && StringUtils.isNotBlank(merchant.getName())) {
            builder.append(" | ").append(merchant.getName());
        }
        if (StringUtils.isNotBlank(product.getCategory())) {
            builder.append(" | category: ").append(product.getCategory());
        }
        builder.append(" | priceBucket: ").append(buildPriceBucket(product.getPrice()));
        builder.append(" | scene: ").append(buildSceneTags(product));
        if (StringUtils.isNotBlank(product.getDescription())) {
            builder.append(" | ").append(product.getDescription());
        }
        return builder.toString();
    }

    private String buildSceneTags(Product product) {
        String name = StringUtils.defaultString(product.getName());
        String category = StringUtils.defaultString(product.getCategory());
        if (containsAny(name, category, "咖啡", "豆浆", "粥", "肠粉")) {
            return "breakfast";
        }
        if (containsAny(name, category, "奶茶", "甜品", "蛋糕", "果饮")) {
            return "afternoon_tea";
        }
        if (containsAny(name, category, "炸鸡", "汉堡", "烧烤", "冒菜", "麻辣烫")) {
            return "late_night";
        }
        if (containsAny(name, category, "沙拉", "轻食", "鸡胸", "荞麦")) {
            return "fitness";
        }
        return "lunch_dinner";
    }

    private boolean containsAny(String name, String category, String... keywords) {
        for (String keyword : keywords) {
            if (StringUtils.contains(name, keyword) || StringUtils.contains(category, keyword)) {
                return true;
            }
        }
        return false;
    }

    private String buildPriceBucket(BigDecimal price) {
        if (price == null) {
            return "unknown";
        }
        if (price.compareTo(new BigDecimal("15")) <= 0) {
            return "low";
        }
        if (price.compareTo(new BigDecimal("30")) <= 0) {
            return "medium";
        }
        return "high";
    }

    private String formatPrice(BigDecimal price) {
        return price == null ? "" : price.stripTrailingZeros().toPlainString();
    }

    private String buildGorseUserId(Long userId) {
        return GORSE_USER_PREFIX + userId;
    }

    private String buildGorseItemId(Long itemId) {
        return GORSE_ITEM_PREFIX + itemId;
    }

    private String formatDateTime(LocalDateTime dateTime) {
        LocalDateTime safeDateTime = dateTime == null ? LocalDateTime.now() : dateTime;
        return safeDateTime.atZone(ZONE_ID).format(DATE_TIME_FORMATTER);
    }

    private <T> int syncInBatches(List<T> payloads, int batchSize, BatchWriter<T> writer) {
        if (payloads == null || payloads.isEmpty()) {
            return 0;
        }

        int totalAffected = 0;
        for (int start = 0; start < payloads.size(); start += batchSize) {
            int end = Math.min(start + batchSize, payloads.size());
            List<T> batch = payloads.subList(start, end);
            int affected = writer.write(batch);
            if (affected <= 0) {
                throw new BusinessException("Failed to sync batch data to Gorse");
            }
            totalAffected += affected;
        }
        return totalAffected;
    }

    private interface BatchWriter<T> {
        int write(List<T> batch);
    }
}
