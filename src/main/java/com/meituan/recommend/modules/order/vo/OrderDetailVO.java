package com.meituan.recommend.modules.order.vo;

import com.meituan.recommend.modules.order.entity.OrderItem;
import com.meituan.recommend.modules.order.entity.Orders;
import lombok.Data;

import java.util.List;

@Data
public class OrderDetailVO {

    private Orders order;
    private List<OrderItem> items;
}
