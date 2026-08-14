package com.ajio.service.impl;

import com.ajio.dto.AddressResponse;
import com.ajio.dto.OrderItemResponse;
import com.ajio.dto.OrderResponse;
import com.ajio.entity.*;
import com.ajio.enums.AddressType;
import com.ajio.enums.OrderStatus;
import com.ajio.enums.PaymentStatus;
import com.ajio.exceptions.*;
import com.ajio.respository.*;
import com.ajio.service.OrderService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final PaymentRepository paymentRepository;
    private final AddressRepository addressRepository;



    @Override
    @Transactional
    public OrderResponse checkout(AddressType addressType) {
        User user = getLoggedInUser();

        Cart cart = cartRepository.findByUserId(user.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Cart not found"));

        if (cart.getCartItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        Address address = addressRepository
                .findByAddressTypeAndUser(addressType, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Address not found"));

        Order order = Order.builder()
                .user(user)
                .orderDate(LocalDateTime.now())
                .status(OrderStatus.PLACED)
                .totalAmount(BigDecimal.ZERO)
                .address(address)
                .build();

        List<OrderItem> orderItems = new ArrayList<>();

        BigDecimal totalAmount = BigDecimal.ZERO;

        for (CartItem cartItem : cart.getCartItems()) {

            Product product = cartItem.getProduct();

            if (product.getStock() < cartItem.getQuantity()) {
                throw new BadRequestException(
                        "Insufficient stock for " + product.getName());
            }

            BigDecimal subtotal = product.getPrice()
                    .multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .price(product.getPrice())
                    .quantity(cartItem.getQuantity())
                    .subtotal(subtotal)
                    .build();

            orderItems.add(orderItem);

            totalAmount = totalAmount.add(subtotal);

            product.setStock(product.getStock() - cartItem.getQuantity());
        }

        order.setOrderItems(orderItems);
        order.setTotalAmount(totalAmount);

        orderRepository.save(order);

        cart.getCartItems().clear();

        cartRepository.save(cart);

        return mapToOrderResponse(order);
    }

    @Override
    public List<OrderResponse> getMyOrders() {

        User user = getLoggedInUser();

        List<Order> orders = orderRepository.findByUser(user);

        return orders.stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    @Override
    public OrderResponse getOrderById(Long orderId) {
        User user = getLoggedInUser();

        Order order = orderRepository.findByIdAndUser(orderId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        return mapToOrderResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {

        User user = getLoggedInUser();

        Order order = orderRepository.findByIdAndUser(orderId, user)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        if (order.getStatus() != OrderStatus.PLACED &&
                order.getStatus() != OrderStatus.CONFIRMED) {

            throw new BadRequestException(
                    "Order cannot be cancelled");
        }

        for (OrderItem item : order.getOrderItems()) {

            Product product = item.getProduct();

            product.setStock(
                    product.getStock() + item.getQuantity()
            );
        }

        order.setStatus(OrderStatus.CANCELLED);

        orderRepository.save(order);

        return mapToOrderResponse(order);
    }

    @Override
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    @Override
    public List<OrderResponse> getOrdersByStatus(OrderStatus status) {

        return orderRepository.findByStatus(status)
                .stream()
                .map(this::mapToOrderResponse)
                .toList();
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId,
                                           OrderStatus status) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        validateOrderStatusTransition(order.getStatus(), status);

        order.setStatus(status);

        orderRepository.save(order);

        return mapToOrderResponse(order);
    }

    private User getLoggedInUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException("User not found"));
    }

    private OrderResponse mapToOrderResponse(Order order) {

        List<OrderItemResponse> items = order.getOrderItems()
                .stream()
                .map(item -> OrderItemResponse.builder()
                        .productId(item.getProduct().getId())
                        .productName(item.getProduct().getName())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getSubtotal())
                        .build())
                .toList();

        Payment payment =
                paymentRepository.findByOrder(order)
                        .orElse(null);

        PaymentStatus paymentStatus;

        if (order.getStatus() == OrderStatus.CANCELLED)
            paymentStatus = PaymentStatus.FAILED;
        else {
            paymentStatus = payment != null
                    ? payment.getPaymentStatus()
                    : PaymentStatus.PENDING;
        }
        Address address = order.getAddress();

        AddressResponse addressResponse = AddressResponse.builder()
                .id(address.getId())
                .fullName(address.getFullName())
                .phoneNumber(address.getPhoneNumber())
                .addressLine1(address.getAddressLine1())
                .addressLine2(address.getAddressLine2())
                .city(address.getCity())
                .state(address.getState())
                .country(address.getCountry())
                .postalCode(address.getPostalCode())
                .addressType(address.getAddressType())
                .build();

        return OrderResponse.builder()
                .orderId(order.getId())
                .orderDate(order.getOrderDate())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .paymentStatus(paymentStatus)
                .address(addressResponse)
                .items(items)
                .build();
    }

    private void validateOrderStatusTransition(OrderStatus currentStatus,
                                               OrderStatus newStatus) {

        if (currentStatus == OrderStatus.CANCELLED) {
            throw new BadRequestException(
                    "Cancelled order cannot be updated");
        }

        if (currentStatus == OrderStatus.DELIVERED) {
            throw new BadRequestException(
                    "Delivered order cannot be updated");
        }

        switch (currentStatus) {

            case PLACED -> {
                if (newStatus != OrderStatus.CONFIRMED &&
                        newStatus != OrderStatus.CANCELLED) {

                    throw new BadRequestException(
                            "Invalid status transition");
                }
            }

            case CONFIRMED -> {
                if (newStatus != OrderStatus.SHIPPED &&
                        newStatus != OrderStatus.CANCELLED) {

                    throw new BadRequestException(
                            "Invalid status transition");
                }
            }

            case SHIPPED -> {
                if (newStatus != OrderStatus.DELIVERED) {

                    throw new BadRequestException(
                            "Invalid status transition");
                }
            }
        }
    }
}
