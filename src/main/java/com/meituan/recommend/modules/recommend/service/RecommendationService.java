package com.meituan.recommend.modules.recommend.service;

import com.meituan.recommend.common.model.PageResult;
import com.meituan.recommend.modules.product.entity.Product;
import com.meituan.recommend.modules.recommend.dto.RecommendProductVO;

import java.util.List;

public interface RecommendationService {

    List<RecommendProductVO> getUserRecommendations(Long userId, Integer n, String strategy);

    PageResult<RecommendProductVO> getUserRecommendationPage(Long userId, Integer page, Integer pageSize, String strategy);

    List<RecommendProductVO> getSimilarItems(Long itemId, Integer n, String strategy);

    PageResult<Product> getHotProductsPage(Integer page, Integer pageSize);

    void evictUserRecommendations(Long userId);

    void evictItemRecommendations(Long itemId);
}
