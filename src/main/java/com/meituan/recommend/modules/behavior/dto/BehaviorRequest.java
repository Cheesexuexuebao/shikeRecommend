package com.meituan.recommend.modules.behavior.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class BehaviorRequest {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "对象ID不能为空")
    private Long itemId;

    private String itemType;

    @NotBlank(message = "行为类型不能为空")
    private String behaviorType;

    private String source;
}
