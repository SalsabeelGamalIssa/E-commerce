package com.foska.ecommerce.payment;

import com.foska.ecommerce.customer.CustomerResponse;
import com.foska.ecommerce.order.PaymentMethod;

import java.math.BigDecimal;

public record PaymentRequest(
        BigDecimal amount,
        PaymentMethod paymentMethod,
        Integer orderId,
        String orderReference,
        CustomerResponse customer
) {
}