package com.meituan.recommend.modules.recommend.config;

import com.meituan.recommend.modules.recommend.constant.RecommendationStrategyConstants;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "gorse")
public class GorseProperties {

    private String baseUrl;
    private String apiKey;
    private String defaultStrategy = RecommendationStrategyConstants.CLASSIC;
    private Integer recommendationCacheTtlSeconds = 30;
    private Integer retryTimes = 3;
    private Long retryIntervalMillis = 500L;
    private Endpoint classic = new Endpoint();
    private Endpoint llm = new Endpoint();

    public Endpoint getEndpoint(String strategy) {
        if (RecommendationStrategyConstants.LLM.equalsIgnoreCase(strategy)) {
            if (llm.isConfigured()) {
                return llm;
            }
            return new Endpoint();
        }

        if (classic.isConfigured()) {
            return classic;
        }

        Endpoint fallback = new Endpoint();
        fallback.setBaseUrl(baseUrl);
        fallback.setApiKey(apiKey);
        return fallback;
    }

    public List<String> getAvailableStrategies() {
        List<String> strategies = new ArrayList<String>();
        if (getEndpoint(RecommendationStrategyConstants.CLASSIC).isConfigured()) {
            strategies.add(RecommendationStrategyConstants.CLASSIC);
        }
        if (getEndpoint(RecommendationStrategyConstants.LLM).isConfigured()) {
            strategies.add(RecommendationStrategyConstants.LLM);
        }
        return strategies.isEmpty() ? Collections.singletonList(RecommendationStrategyConstants.CLASSIC) : strategies;
    }

    @Data
    public static class Endpoint {

        private String baseUrl;
        private String apiKey;

        public boolean isConfigured() {
            return baseUrl != null && baseUrl.trim().length() > 0;
        }
    }
}
