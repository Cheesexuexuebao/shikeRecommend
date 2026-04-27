package com.meituan.recommend.modules.behavior.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meituan.recommend.common.exception.BusinessException;
import com.meituan.recommend.modules.behavior.constant.BehaviorTypeConstants;
import com.meituan.recommend.modules.behavior.dto.BehaviorRequest;
import com.meituan.recommend.modules.behavior.entity.UserBehavior;
import com.meituan.recommend.modules.behavior.mapper.UserBehaviorMapper;
import com.meituan.recommend.modules.behavior.service.UserBehaviorService;
import com.meituan.recommend.modules.behavior.vo.BehaviorRecordVO;
import com.meituan.recommend.modules.recommend.client.GorseClient;
import com.meituan.recommend.modules.recommend.config.GorseProperties;
import com.meituan.recommend.modules.recommend.service.RecommendationService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserBehaviorServiceImpl extends ServiceImpl<UserBehaviorMapper, UserBehavior> implements UserBehaviorService {

    private static final String DEFAULT_ITEM_TYPE = "product";
    private static final String DEFAULT_SOURCE = "app";

    private final GorseClient gorseClient;
    private final GorseProperties gorseProperties;
    private final RecommendationService recommendationService;

    public UserBehaviorServiceImpl(GorseClient gorseClient,
                                   GorseProperties gorseProperties,
                                   RecommendationService recommendationService) {
        this.gorseClient = gorseClient;
        this.gorseProperties = gorseProperties;
        this.recommendationService = recommendationService;
    }

    @Override
    public BehaviorRecordVO saveBehavior(BehaviorRequest request) {
        validateBehaviorType(request.getBehaviorType());

        UserBehavior userBehavior = new UserBehavior();
        userBehavior.setUserId(request.getUserId());
        userBehavior.setItemId(request.getItemId());
        userBehavior.setItemType(StringUtils.defaultIfBlank(request.getItemType(), DEFAULT_ITEM_TYPE));
        userBehavior.setBehaviorType(request.getBehaviorType());
        userBehavior.setSource(StringUtils.defaultIfBlank(request.getSource(), DEFAULT_SOURCE));

        boolean saveSuccess = this.save(userBehavior);
        boolean gorseSyncSuccess = false;
        if (saveSuccess) {
            recommendationService.evictUserRecommendations(request.getUserId());
            recommendationService.evictItemRecommendations(request.getItemId());
            gorseSyncSuccess = submitToAllStrategies(request.getBehaviorType(), request.getUserId(), request.getItemId());
        }

        BehaviorRecordVO recordVO = new BehaviorRecordVO();
        recordVO.setSaveSuccess(saveSuccess);
        recordVO.setGorseSyncSuccess(gorseSyncSuccess);
        recordVO.setBehaviorType(request.getBehaviorType());
        recordVO.setUserId(buildGorseUserId(request.getUserId()));
        recordVO.setItemId(buildGorseItemId(request.getItemId()));
        return recordVO;
    }

    @Override
    public BehaviorRecordVO recordClick(Long userId, Long itemId) {
        return saveBehavior(buildRequest(userId, itemId, BehaviorTypeConstants.CLICK));
    }

    @Override
    public BehaviorRecordVO recordCart(Long userId, Long itemId) {
        return saveBehavior(buildRequest(userId, itemId, BehaviorTypeConstants.CART));
    }

    @Override
    public BehaviorRecordVO recordBuy(Long userId, Long itemId) {
        return saveBehavior(buildRequest(userId, itemId, BehaviorTypeConstants.BUY));
    }

    @Override
    public BehaviorRecordVO recordLike(Long userId, Long itemId) {
        return saveBehavior(buildRequest(userId, itemId, BehaviorTypeConstants.LIKE));
    }

    @Override
    public List<UserBehavior> listByUserId(Long userId) {
        return this.list(new LambdaQueryWrapper<UserBehavior>()
                .eq(UserBehavior::getUserId, userId)
                .orderByDesc(UserBehavior::getCreateTime));
    }

    private boolean submitToAllStrategies(String feedbackType, Long userId, Long itemId) {
        boolean allSuccess = true;
        for (String strategy : gorseProperties.getAvailableStrategies()) {
            boolean currentSuccess = gorseClient.submitFeedback(
                    strategy,
                    feedbackType,
                    buildGorseUserId(userId),
                    buildGorseItemId(itemId)
            );
            allSuccess = allSuccess && currentSuccess;
        }
        return allSuccess;
    }

    private BehaviorRequest buildRequest(Long userId, Long itemId, String behaviorType) {
        BehaviorRequest request = new BehaviorRequest();
        request.setUserId(userId);
        request.setItemId(itemId);
        request.setItemType(DEFAULT_ITEM_TYPE);
        request.setBehaviorType(behaviorType);
        request.setSource(DEFAULT_SOURCE);
        return request;
    }

    private void validateBehaviorType(String behaviorType) {
        if (!StringUtils.equalsAny(behaviorType,
                BehaviorTypeConstants.CLICK,
                BehaviorTypeConstants.CART,
                BehaviorTypeConstants.BUY,
                BehaviorTypeConstants.LIKE)) {
            throw new BusinessException("Behavior type only supports click, cart, buy, like");
        }
    }

    private String buildGorseUserId(Long userId) {
        return "u" + userId;
    }

    private String buildGorseItemId(Long itemId) {
        return "sku_" + itemId;
    }
}
