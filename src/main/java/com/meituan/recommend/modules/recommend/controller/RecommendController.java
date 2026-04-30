package com.meituan.recommend.modules.recommend.controller;

import com.meituan.recommend.common.model.PageResult;
import com.meituan.recommend.common.result.Result;
import com.meituan.recommend.modules.product.entity.Product;
import com.meituan.recommend.modules.recommend.config.GorseProperties;
import com.meituan.recommend.modules.recommend.dto.GorseSyncSummary;
import com.meituan.recommend.modules.recommend.dto.RecommendProductVO;
import com.meituan.recommend.modules.recommend.service.GorseSyncService;
import com.meituan.recommend.modules.recommend.service.RecommendationService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/recommend")
public class RecommendController {

    private final RecommendationService recommendationService;
    private final GorseSyncService gorseSyncService;
    private final GorseProperties gorseProperties;

    public RecommendController(RecommendationService recommendationService,
                               GorseSyncService gorseSyncService,
                               GorseProperties gorseProperties) {
        this.recommendationService = recommendationService;
        this.gorseSyncService = gorseSyncService;
        this.gorseProperties = gorseProperties;
    }

    @GetMapping("/strategies")
    public Result<List<String>> getAvailableStrategies() {
        return Result.success(gorseProperties.getAvailableStrategies());
    }

    @GetMapping("/user/{userId}")
    public Result<List<RecommendProductVO>> recommendByUser(@PathVariable Long userId,
                                                            @RequestParam(defaultValue = "10") Integer n,
                                                            @RequestParam(required = false) String strategy) {
        return Result.success(recommendationService.getUserRecommendations(userId, n, strategy));
    }

    @GetMapping("/user/{userId}/page")
    public Result<PageResult<RecommendProductVO>> recommendByUserPage(@PathVariable Long userId,
                                                                      @RequestParam(defaultValue = "1") Integer page,
                                                                      @RequestParam(defaultValue = "8") Integer pageSize,
                                                                      @RequestParam(required = false) String strategy) {
        return Result.success(recommendationService.getUserRecommendationPage(userId, page, pageSize, strategy));
    }

    @GetMapping("/item/{itemId}")
    public Result<List<RecommendProductVO>> recommendByItem(@PathVariable Long itemId,
                                                            @RequestParam(defaultValue = "10") Integer n,
                                                            @RequestParam(required = false) String strategy) {
        return Result.success(recommendationService.getSimilarItems(itemId, n, strategy));
    }

    @GetMapping("/hot")
    public Result<PageResult<Product>> hotProducts(@RequestParam(defaultValue = "1") Integer page,
                                                   @RequestParam(defaultValue = "8") Integer pageSize) {
        return Result.success(recommendationService.getHotProductsPage(page, pageSize));
    }

    @PostMapping("/sync/gorse")
    public Result<List<GorseSyncSummary>> syncGorseData(@RequestParam(defaultValue = "all") String strategy) {
        return Result.success(gorseSyncService.syncHistoricalData(strategy));
    }
}
