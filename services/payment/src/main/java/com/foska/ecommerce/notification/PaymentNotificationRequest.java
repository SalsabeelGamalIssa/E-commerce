package com.foska.ecommerce.notification;


import com.foska.ecommerce.payment.PaymentMethod;
import com.foska.ecommerce.payment.PaymentMethod;

import java.math.BigDecimal;

public record PaymentNotificationRequest(
        String orderReference,
        BigDecimal amount,
        com.foska.ecommerce.payment.PaymentMethod paymentMethod,
        String customerFirstname,
        String customerLastname,
        String customerEmail
) {
}
