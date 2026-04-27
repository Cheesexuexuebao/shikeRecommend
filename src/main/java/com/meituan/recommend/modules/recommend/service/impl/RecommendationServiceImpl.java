package com.meituan.recommend.modules.recommend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.meituan.recommend.common.model.PageResult;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meituan.recommend.common.exception.BusinessException;
import com.meituan.recommend.modules.product.entity.Product;
import com.meituan.recommend.modules.product.service.ProductService;
import com.meituan.recommend.modules.recommend.config.GorseProperties;
import com.meituan.recommend.modules.recommend.constant.RecommendationStrategyConstants;
import com.meituan.recommend.modules.recommend.dto.RecommendProductVO;
import com.meituan.recommend.modules.recommend.service.RecommendationService;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class RecommendationServiceImpl implements RecommendationService {

    private static final int DEFAULT_RECOMMEND_COUNT = 10;
    private static final int DEFAULT_PAGE_SIZE = 8;
    private static final int MAX_RECOMMEND_POOL_SIZE = 100;
    private static final String USER_CACHE_KEY_PREFIX = "recommend:user:";
    private static final String ITEM_CACHE_KEY_PREFIX = "recommend:item:";
    private static final String USER_POOL_CACHE_KEY_PREFIX = "recommend:user:pool:";
    private static final String GORSE_USER_PREFIX = "u";
    private static final String GORSE_ITEM_PREFIX = "sku_";

    private final RestTemplate restTemplate;
    private final GorseProperties gorseProperties;
    private final ProductService productService;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper;

    public RecommendationServiceImpl(RestTemplate restTemplate,
                                     GorseProperties gorseProperties,
                                     ProductService productService,
                                     RedisTemplate<String, Object> redisTemplate,
                                     ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.gorseProperties = gorseProperties;
        this.productService = productService;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
    }

    @Override
    public List<RecommendProductVO> getUserRecommendations(Long userId, Integer n, String strategy) {
        int size = normalizeSize(n);
        String resolvedStrategy = normalizeStrategy(strategy);
        String cacheKey = USER_CACHE_KEY_PREFIX + resolvedStrategy + ":" + userId + ":" + size;
        List<RecommendProductVO> cachedProducts = getCachedRecommendations(cacheKey);
        if (cachedProducts != null) {
            return cachedProducts;
        }

        String url = UriComponentsBuilder
                .fromHttpUrl(gorseProperties.getEndpoint(resolvedStrategy).getBaseUrl() + "/api/recommend/" + buildGorseUserId(userId))
                .queryParam("n", size)
                .toUriString();

        List<RecommendProductVO> recommendProducts = buildRecommendProducts(fetchGorseRecommendations(url, resolvedStrategy));
        cacheRecommendations(cacheKey, recommendProducts);
        return recommendProducts;
    }

    @Override
    public PageResult<RecommendProductVO> getUserRecommendationPage(Long userId, Integer page, Integer pageSize, String strategy) {
        int pageNo = normalizePage(page);
        int size = normalizePageSize(pageSize);
        String resolvedStrategy = normalizeStrategy(strategy);
        String cacheKey = USER_POOL_CACHE_KEY_PREFIX + resolvedStrategy + ":" + userId;
        List<RecommendProductVO> cachedProducts = getCachedRecommendations(cacheKey);
        if (cachedProducts == null) {
            String url = UriComponentsBuilder
                    .fromHttpUrl(gorseProperties.getEndpoint(resolvedStrategy).getBaseUrl() + "/api/recommend/" + buildGorseUserId(userId))
                    .queryParam("n", MAX_RECOMMEND_POOL_SIZE)
                    .toUriString();
            cachedProducts = buildRecommendProducts(fetchGorseRecommendations(url, resolvedStrategy));
            cacheRecommendations(cacheKey, cachedProducts);
        }
        return slicePage(cachedProducts, pageNo, size);
    }

    @Override
    public List<RecommendProductVO> getSimilarItems(Long itemId, Integer n, String strategy) {
        int size = normalizeSize(n);
        String resolvedStrategy = normalizeStrategy(strategy);
        String cacheKey = ITEM_CACHE_KEY_PREFIX + resolvedStrategy + ":" + itemId + ":" + size;
        List<RecommendProductVO> cachedProducts = getCachedRecommendations(cacheKey);
        if (cachedProducts != null) {
            return cachedProducts;
        }

        String url = UriComponentsBuilder
                .fromHttpUrl(gorseProperties.getEndpoint(resolvedStrategy).getBaseUrl() + "/api/item/" + buildGorseItemId(itemId) + "/neighbors")
                .queryParam("n", size)
                .toUriString();

        List<RecommendProductVO> recommendProducts = buildRecommendProducts(fetchGorseRecommendations(url, resolvedStrategy));
        cacheRecommendations(cacheKey, recommendProducts);
        return recommendProducts;
    }

    @Override
    public PageResult<Product> getHotProductsPage(Integer page, Integer pageSize) {
        int pageNo = normalizePage(page);
        int size = normalizePageSize(pageSize);
        Page<Product> pager = new Page<Product>(pageNo, size);
        Page<Product> result = productService.page(
                pager,
                new LambdaQueryWrapper<Product>()
                        .eq(Product::getStatus, 1)
                        .orderByDesc(Product::getSales)
                        .orderByAsc(Product::getId)
        );
        return new PageResult<Product>(
                Long.valueOf(pageNo),
                Long.valueOf(size),
                result.getTotal(),
                result.getRecords()
        );
    }

    @Override
    public void evictUserRecommendations(Long userId) {
        deleteByPattern(USER_CACHE_KEY_PREFIX + "*:" + userId + ":*");
        deleteByPattern(USER_POOL_CACHE_KEY_PREFIX + "*:" + userId);
    }

    @Override
    public void evictItemRecommendations(Long itemId) {
        deleteByPattern(ITEM_CACHE_KEY_PREFIX + "*:" + itemId + ":*");
    }

    private List<RecommendProductVO> getCachedRecommendations(String cacheKey) {
        Object cachedValue = redisTemplate.opsForValue().get(cacheKey);
        if (cachedValue == null) {
            return null;
        }
        return objectMapper.convertValue(cachedValue, new TypeReference<List<RecommendProductVO>>() {
        });
    }

    private void cacheRecommendations(String cacheKey, List<RecommendProductVO> recommendProducts) {
        long ttlSeconds = gorseProperties.getRecommendationCacheTtlSeconds() == null
                ? 30L
                : gorseProperties.getRecommendationCacheTtlSeconds().longValue();
        redisTemplate.opsForValue().set(cacheKey, recommendProducts, ttlSeconds, TimeUnit.SECONDS);
    }

    private void deleteByPattern(String pattern) {
        Set<String> keys = redisTemplate.keys(pattern);
        if (keys != null && !keys.isEmpty()) {
            redisTemplate.delete(keys);
        }
    }

    private List<GorseRecommendItem> fetchGorseRecommendations(String url, String strategy) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String apiKey = gorseProperties.getEndpoint(strategy).getApiKey();
        if (StringUtils.isNotBlank(apiKey)) {
            headers.set("X-API-Key", apiKey);
        }

        try {
            ResponseEntity<List<Object>> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    new HttpEntity<Object>(null, headers),
                    new ParameterizedTypeReference<List<Object>>() {
                    }
            );
            return parseGorseResponse(response.getBody());
        } catch (RestClientException exception) {
            log.error("Failed to call Gorse recommendation api, strategy={}, url={}", strategy, url, exception);
            throw new BusinessException("Failed to call Gorse recommendation api");
        }
    }

    private List<GorseRecommendItem> parseGorseResponse(List<Object> responseBody) {
        if (responseBody == null || responseBody.isEmpty()) {
            return Collections.emptyList();
        }

        List<GorseRecommendItem> recommendItems = new ArrayList<GorseRecommendItem>();
        for (Object responseItem : responseBody) {
            GorseRecommendItem recommendItem = parseGorseItem(responseItem);
            if (recommendItem != null && recommendItem.getProductId() != null) {
                recommendItems.add(recommendItem);
            }
        }
        return recommendItems;
    }

    private GorseRecommendItem parseGorseItem(Object responseItem) {
        if (responseItem == null) {
            return null;
        }

        if (responseItem instanceof Map) {
            Map<?, ?> itemMap = (Map<?, ?>) responseItem;
            Long productId = parseProductId(firstNonNull(
                    itemMap.get("Id"),
                    itemMap.get("id"),
                    itemMap.get("ItemId"),
                    itemMap.get("itemId"),
                    itemMap.get("item_id")
            ));
            if (productId == null) {
                return null;
            }

            Double score = parseScore(firstNonNull(itemMap.get("Score"), itemMap.get("score")));
            return new GorseRecommendItem(productId, score);
        }

        Long productId = parseProductId(responseItem);
        if (productId == null) {
            return null;
        }
        return new GorseRecommendItem(productId, null);
    }

    private List<RecommendProductVO> buildRecommendProducts(List<GorseRecommendItem> gorseRecommendItems) {
        if (gorseRecommendItems.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> productIds = new LinkedHashSet<Long>();
        for (GorseRecommendItem gorseRecommendItem : gorseRecommendItems) {
            productIds.add(gorseRecommendItem.getProductId());
        }

        List<Product> products = productService.listByIds(new ArrayList<Long>(productIds));
        if (products == null || products.isEmpty()) {
            return Collections.emptyList();
        }

        Map<Long, Product> productMap = new HashMap<Long, Product>();
        for (Product product : products) {
            productMap.put(product.getId(), product);
        }

        List<RecommendProductVO> recommendProducts = new ArrayList<RecommendProductVO>();
        for (GorseRecommendItem gorseRecommendItem : gorseRecommendItems) {
            Product product = productMap.get(gorseRecommendItem.getProductId());
            if (product == null) {
                log.warn("Recommended product not found in MySQL, productId={}", gorseRecommendItem.getProductId());
                continue;
            }

            RecommendProductVO recommendProductVO = new RecommendProductVO();
            BeanUtils.copyProperties(product, recommendProductVO);
            recommendProductVO.setScore(gorseRecommendItem.getScore());
            recommendProducts.add(recommendProductVO);
        }
        return recommendProducts;
    }

    private int normalizeSize(Integer n) {
        if (n == null || n <= 0) {
            return DEFAULT_RECOMMEND_COUNT;
        }
        return n;
    }

    private int normalizePage(Integer page) {
        if (page == null || page <= 0) {
            return 1;
        }
        return page;
    }

    private int normalizePageSize(Integer pageSize) {
        if (pageSize == null || pageSize <= 0) {
            return DEFAULT_PAGE_SIZE;
        }
        return Math.min(pageSize, 20);
    }

    private String normalizeStrategy(String strategy) {
        String resolvedStrategy = StringUtils.defaultIfBlank(strategy, gorseProperties.getDefaultStrategy());
        if (RecommendationStrategyConstants.LLM.equalsIgnoreCase(resolvedStrategy)) {
            return RecommendationStrategyConstants.LLM;
        }
        return RecommendationStrategyConstants.CLASSIC;
    }

    private PageResult<RecommendProductVO> slicePage(List<RecommendProductVO> products, int page, int pageSize) {
        if (products == null || products.isEmpty()) {
            return PageResult.empty(Long.valueOf(page), Long.valueOf(pageSize));
        }

        int start = Math.max((page - 1) * pageSize, 0);
        if (start >= products.size()) {
            return new PageResult<RecommendProductVO>(
                    Long.valueOf(page),
                    Long.valueOf(pageSize),
                    Long.valueOf(products.size()),
                    Collections.<RecommendProductVO>emptyList()
            );
        }

        int end = Math.min(start + pageSize, products.size());
        return new PageResult<RecommendProductVO>(
                Long.valueOf(page),
                Long.valueOf(pageSize),
                Long.valueOf(products.size()),
                new ArrayList<RecommendProductVO>(products.subList(start, end))
        );
    }

    private String buildGorseUserId(Long userId) {
        return GORSE_USER_PREFIX + userId;
    }

    private String buildGorseItemId(Long itemId) {
        return GORSE_ITEM_PREFIX + itemId;
    }

    private Long parseProductId(Object rawItemId) {
        if (rawItemId == null) {
            return null;
        }
        if (rawItemId instanceof Number) {
            return ((Number) rawItemId).longValue();
        }

        String itemIdText = String.valueOf(rawItemId).trim();
        if (StringUtils.startsWith(itemIdText, GORSE_ITEM_PREFIX)) {
            itemIdText = itemIdText.substring(GORSE_ITEM_PREFIX.length());
        }
        if (!StringUtils.isNumeric(itemIdText)) {
            return null;
        }
        return Long.valueOf(itemIdText);
    }

    private Double parseScore(Object scoreValue) {
        if (scoreValue == null) {
            return null;
        }
        if (scoreValue instanceof Number) {
            return ((Number) scoreValue).doubleValue();
        }
        try {
            return Double.valueOf(String.valueOf(scoreValue));
        } catch (NumberFormatException exception) {
            return null;
        }
    }

    private Object firstNonNull(Object... values) {
        if (values == null) {
            return null;
        }
        for (Object value : values) {
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private static class GorseRecommendItem {

        private final Long productId;
        private final Double score;

        private GorseRecommendItem(Long productId, Double score) {
            this.productId = productId;
            this.score = score;
        }

        private Long getProductId() {
            return productId;
        }

        private Double getScore() {
            return score;
        }
    }
}
