package com.ajio.service;

import com.ajio.entity.Order;
import com.ajio.entity.Payment;

public interface EmailService {

    void sendOrderConfirmation(Order order, Payment payment);

}