package com.meituan.recommend.modules.recommend.client.impl;

import com.meituan.recommend.common.exception.BusinessException;
import com.meituan.recommend.modules.recommend.client.GorseClient;
import com.meituan.recommend.modules.recommend.config.GorseProperties;
import com.meituan.recommend.modules.recommend.dto.GorseFeedbackRequest;
import com.meituan.recommend.modules.recommend.dto.GorseItemRequest;
import com.meituan.recommend.modules.recommend.dto.GorseUserRequest;
import com.meituan.recommend.modules.recommend.dto.GorseWriteResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class GorseClientImpl implements GorseClient {

    private final RestTemplate restTemplate;
    private final GorseProperties gorseProperties;

    public GorseClientImpl(RestTemplate restTemplate, GorseProperties gorseProperties) {
        this.restTemplate = restTemplate;
        this.gorseProperties = gorseProperties;
    }

    @Override
    public boolean submitFeedback(String strategy, String feedbackType, String userId, String itemId) {
        GorseFeedbackRequest request = new GorseFeedbackRequest();
        request.setFeedbackType(feedbackType);
        request.setUserId(userId);
        request.setItemId(itemId);
        request.setValue(1D);
        request.setTimestamp(OffsetDateTime.now().toString());
        request.setComment("");
        return postForAcceptedBatch(strategy, "/api/feedback", Collections.singletonList(request), "feedbacks") > 0;
    }

    @Override
    public int insertUsers(String strategy, List<GorseUserRequest> users) {
        return postForAcceptedBatch(strategy, "/api/users", users, "users");
    }

    @Override
    public int insertItems(String strategy, List<GorseItemRequest> items) {
        return postForAcceptedBatch(strategy, "/api/items", items, "items");
    }

    @Override
    public int overwriteFeedbacks(String strategy, List<GorseFeedbackRequest> feedbacks) {
        return putForAcceptedBatch(strategy, "/api/feedback", feedbacks, "feedbacks");
    }

    private int postForAcceptedBatch(String strategy, String path, List<?> requestBody, String payloadName) {
        return executeWithRetry(strategy, path, requestBody, payloadName, false);
    }

    private int putForAcceptedBatch(String strategy, String path, List<?> requestBody, String payloadName) {
        return executeWithRetry(strategy, path, requestBody, payloadName, true);
    }

    private int executeWithRetry(String strategy, String path, List<?> requestBody, String payloadName, boolean usePut) {
        String url = buildUrl(strategy, path);
        int maxRetryTimes = gorseProperties.getRetryTimes() == null ? 3 : gorseProperties.getRetryTimes();
        long retryIntervalMillis = gorseProperties.getRetryIntervalMillis() == null ? 500L : gorseProperties.getRetryIntervalMillis();

        for (int attempt = 1; attempt <= maxRetryTimes; attempt++) {
            try {
                HttpEntity<Object> requestEntity = new HttpEntity<Object>(requestBody, buildHeaders(strategy));
                ResponseEntity<GorseWriteResponse> response;
                if (usePut) {
                    response = restTemplate.exchange(url, org.springframework.http.HttpMethod.PUT, requestEntity, GorseWriteResponse.class);
                } else {
                    response = restTemplate.postForEntity(url, requestEntity, GorseWriteResponse.class);
                }

                Integer rowAffected = response.getBody() == null ? null : response.getBody().getRowAffected();
                int affected = rowAffected == null ? requestBody.size() : rowAffected;
                if (affected <= 0) {
                    affected = requestBody.size();
                }
                log.info("Gorse {} submitted successfully, strategy={}, path={}, affected={}, batchSize={}",
                        payloadName, strategy, path, affected, requestBody.size());
                return affected;
            } catch (RestClientException exception) {
                log.error("Failed to submit Gorse {}, strategy={}, attempt={}/{}, path={}",
                        payloadName, strategy, attempt, maxRetryTimes, path, exception);
                if (attempt < maxRetryTimes) {
                    sleepQuietly(retryIntervalMillis);
                }
            }
        }

        log.warn("Gorse {} submission failed after retries, strategy={}, path={}", payloadName, strategy, path);
        return 0;
    }

    private HttpHeaders buildHeaders(String strategy) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String apiKey = gorseProperties.getEndpoint(strategy).getApiKey();
        if (StringUtils.isNotBlank(apiKey)) {
            headers.set("X-API-Key", apiKey);
        }
        return headers;
    }

    private String buildUrl(String strategy, String path) {
        String baseUrl = gorseProperties.getEndpoint(strategy).getBaseUrl();
        if (StringUtils.isBlank(baseUrl)) {
            throw new BusinessException("Gorse base url is not configured for strategy: " + strategy);
        }
        return baseUrl + path;
    }

    private void sleepQuietly(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log.warn("Retry sleep interrupted while submitting Gorse payload");
        }
    }
}
