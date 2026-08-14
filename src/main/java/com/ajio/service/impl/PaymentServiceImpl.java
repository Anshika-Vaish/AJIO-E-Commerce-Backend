package com.ajio.service.impl;

import com.ajio.dto.PaymentRequest;
import com.ajio.dto.PaymentResponse;
import com.ajio.entity.Order;
import com.ajio.entity.Payment;
import com.ajio.enums.OrderStatus;
import com.ajio.enums.PaymentStatus;
import com.ajio.exceptions.BadRequestException;
import com.ajio.exceptions.ResourceNotFoundException;
import com.ajio.respository.OrderRepository;
import com.ajio.respository.PaymentRepository;
import com.ajio.service.EmailService;
import com.ajio.service.PaymentService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepository;

    private final OrderRepository orderRepository;

    private final EmailService emailService;


    @Override
    @Transactional
    public PaymentResponse makePayment(PaymentRequest request) {

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));


        Optional<Payment> existingPayment =
                paymentRepository.findByOrder(order);

        if (existingPayment.isPresent()
                && existingPayment.get().getPaymentStatus() == PaymentStatus.SUCCESS) {

            throw new BadRequestException(
                    "Payment already completed for this order.");
        }

        Payment payment = Payment.builder()
                .order(order)
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus(PaymentStatus.SUCCESS)
                .transactionId(UUID.randomUUID().toString())
                .amount(order.getTotalAmount())
                .createdAt(LocalDateTime.now())
                .build();

        paymentRepository.save(payment);

        order.setStatus(OrderStatus.CONFIRMED);

        orderRepository.save(order);

        emailService.sendOrderConfirmation(order, payment);

        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .orderId(order.getId())
                .paymentStatus(payment.getPaymentStatus())
                .transactionId(payment.getTransactionId())
                .amount(payment.getAmount())
                .build();
    }

    @Override
    public PaymentResponse getPaymentByOrder(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Order not found"));

        Payment payment = paymentRepository.findByOrder(order)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Payment not found"));

        return PaymentResponse.builder()
                .paymentId(payment.getId())
                .orderId(order.getId())
                .paymentStatus(payment.getPaymentStatus())
                .transactionId(payment.getTransactionId())
                .amount(payment.getAmount())
                .build();
    }
}
