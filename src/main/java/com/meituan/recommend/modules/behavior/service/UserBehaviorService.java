package com.meituan.recommend.modules.behavior.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.meituan.recommend.modules.behavior.dto.BehaviorRequest;
import com.meituan.recommend.modules.behavior.entity.UserBehavior;
import com.meituan.recommend.modules.behavior.vo.BehaviorRecordVO;

import java.util.List;

public interface UserBehaviorService extends IService<UserBehavior> {

    BehaviorRecordVO saveBehavior(BehaviorRequest request);

    BehaviorRecordVO recordClick(Long userId, Long itemId);

    BehaviorRecordVO recordCart(Long userId, Long itemId);

    BehaviorRecordVO recordBuy(Long userId, Long itemId);

    BehaviorRecordVO recordLike(Long userId, Long itemId);

    List<UserBehavior> listByUserId(Long userId);
}
