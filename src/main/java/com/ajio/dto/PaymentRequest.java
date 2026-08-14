package com.ajio.dto;

import com.ajio.enums.PaymentMethod;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PaymentRequest {

    private Long orderId;

    private PaymentMethod paymentMethod;

}