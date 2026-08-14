package com.ajio.service;

import com.ajio.dto.PaymentRequest;
import com.ajio.dto.PaymentResponse;

public interface PaymentService {

    PaymentResponse makePayment(PaymentRequest request);

    PaymentResponse getPaymentByOrder(Long orderId);

}