package com.foska.ecommerce.kafka;

import com.foska.ecommerce.customer.CustomerResponse;
import com.foska.ecommerce.order.PaymentMethod;
import com.foska.ecommerce.product.PurchaseResponse;

import java.math.BigDecimal;
import java.util.List;

public record OrderConfirmation(
        String orderReference,
        BigDecimal totalAmount,
        PaymentMethod paymentMethod,
        CustomerResponse customer,
        List<PurchaseResponse> products
) {
}
