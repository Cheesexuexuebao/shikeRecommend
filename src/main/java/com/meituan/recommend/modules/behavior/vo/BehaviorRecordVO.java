package com.meituan.recommend.modules.behavior.vo;

import lombok.Data;

@Data
public class BehaviorRecordVO {

    private Boolean saveSuccess;
    private Boolean gorseSyncSuccess;
    private String behaviorType;
    private String userId;
    private String itemId;
}
