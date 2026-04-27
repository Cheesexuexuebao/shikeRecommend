package com.meituan.recommend.modules.order.dto;

import lombok.Data;

import javax.validation.Valid;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class CreateOrderRequest {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "商户ID不能为空")
    private Long merchantId;

    private String remark;

    @Valid
    @NotEmpty(message = "订单项不能为空")
    private List<CreateOrderItemRequest> items;
}
