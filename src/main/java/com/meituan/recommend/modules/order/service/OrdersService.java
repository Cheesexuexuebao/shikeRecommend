package com.meituan.recommend.modules.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.meituan.recommend.modules.order.dto.CreateOrderRequest;
import com.meituan.recommend.modules.order.entity.Orders;
import com.meituan.recommend.modules.order.vo.OrderDetailVO;

import java.util.List;

public interface OrdersService extends IService<Orders> {

    Long createOrder(CreateOrderRequest request);

    OrderDetailVO getOrderDetail(Long orderId);

    List<Orders> listByUserId(Long userId);
}
