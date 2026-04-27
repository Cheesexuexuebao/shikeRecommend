package com.meituan.recommend.modules.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.meituan.recommend.common.exception.BusinessException;
import com.meituan.recommend.modules.behavior.service.UserBehaviorService;
import com.meituan.recommend.modules.order.dto.CreateOrderItemRequest;
import com.meituan.recommend.modules.order.dto.CreateOrderRequest;
import com.meituan.recommend.modules.order.entity.OrderItem;
import com.meituan.recommend.modules.order.entity.Orders;
import com.meituan.recommend.modules.order.mapper.OrderItemMapper;
import com.meituan.recommend.modules.order.mapper.OrdersMapper;
import com.meituan.recommend.modules.order.service.OrdersService;
import com.meituan.recommend.modules.order.vo.OrderDetailVO;
import com.meituan.recommend.modules.product.entity.Product;
import com.meituan.recommend.modules.product.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class OrdersServiceImpl extends ServiceImpl<OrdersMapper, Orders> implements OrdersService {

    private final OrderItemMapper orderItemMapper;
    private final ProductService productService;
    private final UserBehaviorService userBehaviorService;

    public OrdersServiceImpl(OrderItemMapper orderItemMapper,
                             ProductService productService,
                             UserBehaviorService userBehaviorService) {
        this.orderItemMapper = orderItemMapper;
        this.productService = productService;
        this.userBehaviorService = userBehaviorService;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createOrder(CreateOrderRequest request) {
        BigDecimal totalAmount = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<OrderItem>();

        for (CreateOrderItemRequest itemRequest : request.getItems()) {
            Product product = productService.getById(itemRequest.getProductId());
            if (product == null) {
                throw new BusinessException("商品不存在，ID: " + itemRequest.getProductId());
            }
            OrderItem orderItem = new OrderItem();
            orderItem.setProductId(product.getId());
            orderItem.setProductName(product.getName());
            orderItem.setPrice(product.getPrice());
            orderItem.setQuantity(itemRequest.getQuantity());
            orderItem.setAmount(product.getPrice().multiply(new BigDecimal(itemRequest.getQuantity())));
            totalAmount = totalAmount.add(orderItem.getAmount());
            orderItems.add(orderItem);
        }

        Orders orders = new Orders();
        orders.setUserId(request.getUserId());
        orders.setMerchantId(request.getMerchantId());
        orders.setRemark(request.getRemark());
        orders.setStatus(1);
        orders.setTotalAmount(totalAmount);
        this.save(orders);

        for (OrderItem orderItem : orderItems) {
            orderItem.setOrderId(orders.getId());
            orderItemMapper.insert(orderItem);
            userBehaviorService.recordBuy(request.getUserId(), orderItem.getProductId());
        }
        return orders.getId();
    }

    @Override
    public OrderDetailVO getOrderDetail(Long orderId) {
        Orders order = this.getById(orderId);
        if (order == null) {
            throw new BusinessException("订单不存在");
        }
        List<OrderItem> items = orderItemMapper.selectList(
                new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId)
        );
        OrderDetailVO orderDetailVO = new OrderDetailVO();
        orderDetailVO.setOrder(order);
        orderDetailVO.setItems(items);
        return orderDetailVO;
    }

    @Override
    public List<Orders> listByUserId(Long userId) {
        return this.list(new LambdaQueryWrapper<Orders>().eq(Orders::getUserId, userId));
    }
}
