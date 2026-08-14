package com.ajio.service.impl;

import com.ajio.entity.Order;
import com.ajio.entity.Payment;
import com.ajio.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;

    private final TemplateEngine templateEngine;

    @Value("${spring.mail.username}")
    private String fromEmail;

    @Override
    public void sendOrderConfirmation(Order order, Payment payment) {

        try {

            MimeMessage message = mailSender.createMimeMessage();

            MimeMessageHelper helper =
                    new MimeMessageHelper(message, true);

            helper.setFrom(fromEmail);

            helper.setTo(order.getUser().getEmail());

            helper.setSubject("Order Confirmation - #" + order.getId());

            Context context = new Context();

            context.setVariable(
                    "customerName",
                    order.getUser().getName()
            );

            context.setVariable(
                    "orderId",
                    order.getId()
            );

            context.setVariable(
                    "transactionId",
                    payment.getTransactionId()
            );

            context.setVariable(
                    "paymentStatus",
                    payment.getPaymentStatus()
            );

            context.setVariable(
                    "amount",
                    order.getTotalAmount()
            );

            String html =
                    templateEngine.process(
                            "order-confirmation",
                            context
                    );

            helper.setText(html, true);

            mailSender.send(message);

            log.info("Order confirmation email sent successfully. Order ID: {}",
                    order.getId());

        } catch (MessagingException | MailException e) {

            log.error("Failed to send order confirmation email for Order ID: {}",
                    order.getId(), e);

        }

    }
}
