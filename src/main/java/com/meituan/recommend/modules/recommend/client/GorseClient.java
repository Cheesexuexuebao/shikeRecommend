package com.meituan.recommend.modules.recommend.client;

import com.meituan.recommend.modules.recommend.dto.GorseFeedbackRequest;
import com.meituan.recommend.modules.recommend.dto.GorseItemRequest;
import com.meituan.recommend.modules.recommend.dto.GorseUserRequest;

import java.util.List;

public interface GorseClient {

    boolean submitFeedback(String strategy, String feedbackType, String userId, String itemId);

    int insertUsers(String strategy, List<GorseUserRequest> users);

    int insertItems(String strategy, List<GorseItemRequest> items);

    int overwriteFeedbacks(String strategy, List<GorseFeedbackRequest> feedbacks);
}
