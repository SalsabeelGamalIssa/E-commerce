package com.foska.ecommerce.orderLine;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderlineRequest(Integer id,
                               Integer orderId,
                               @NotNull(message = "ProductId is mandatory" ) Integer productId,
                               @Positive(message = "Quantity is mandatory" ) double quantity) {
}
