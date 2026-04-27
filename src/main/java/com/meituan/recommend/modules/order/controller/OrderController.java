package com.meituan.recommend.modules.order.controller;

import com.meituan.recommend.common.result.Result;
import com.meituan.recommend.modules.order.dto.CreateOrderRequest;
import com.meituan.recommend.modules.order.entity.Orders;
import com.meituan.recommend.modules.order.service.OrdersService;
import com.meituan.recommend.modules.order.vo.OrderDetailVO;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 订单管理控制器
 * 负责订单创建、订单详情查询及用户订单列表查询。
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrdersService ordersService;

    public OrderController(OrdersService ordersService) {
        this.ordersService = ordersService;
    }

    /**
     * 创建订单。
     */
    @PostMapping
    public Result<Long> create(@Validated @RequestBody CreateOrderRequest request) {
        return Result.success(ordersService.createOrder(request));
    }

    /**
     * 根据订单 ID 查询订单详情。
     */
    @GetMapping("/{id}")
    public Result<OrderDetailVO> detail(@PathVariable Long id) {
        return Result.success(ordersService.getOrderDetail(id));
    }

    /**
     * 根据用户 ID 查询订单列表。
     */
    @GetMapping("/user/{userId}")
    public Result<List<Orders>> listByUser(@PathVariable Long userId) {
        return Result.success(ordersService.listByUserId(userId));
    }
}
