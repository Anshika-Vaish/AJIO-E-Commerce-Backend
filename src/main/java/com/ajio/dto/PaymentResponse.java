package com.ajio.dto;

import com.ajio.enums.PaymentStatus;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Builder
public class PaymentResponse {

    private Long paymentId;

    private Long orderId;

    private PaymentStatus paymentStatus;

    private String transactionId;

    private BigDecimal amount;

}