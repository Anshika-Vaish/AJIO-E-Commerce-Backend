package com.ajio.service;

import com.ajio.dto.OrderResponse;
import com.ajio.enums.AddressType;
import com.ajio.enums.OrderStatus;

import java.util.List;

public interface OrderService {

    OrderResponse checkout(AddressType addressType);

    List<OrderResponse> getMyOrders();

    OrderResponse getOrderById(Long orderId);

    OrderResponse cancelOrder(Long orderId);

    List<OrderResponse> getAllOrders();

    List<OrderResponse> getOrdersByStatus(OrderStatus status);

    OrderResponse updateOrderStatus(Long orderId, OrderStatus status);

}