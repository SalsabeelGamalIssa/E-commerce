package com.foska.ecommerce.order;

import com.foska.ecommerce.customer.CustomerClient;
import com.foska.ecommerce.exception.BusinessException;
import com.foska.ecommerce.kafka.OrderConfirmation;
import com.foska.ecommerce.kafka.OrderProducer;
import com.foska.ecommerce.orderLine.OrderLine;
import com.foska.ecommerce.orderLine.OrderLineService;
import com.foska.ecommerce.orderLine.OrderlineRequest;
import com.foska.ecommerce.payment.PaymentClient;
import com.foska.ecommerce.payment.PaymentRequest;
import com.foska.ecommerce.product.ProductClient;
import com.foska.ecommerce.product.PurchaseRequest;
import com.foska.ecommerce.product.PurchaseResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderService {
    private final OrderProducer orderProducer;
    private final OrderRepository repository;
    private final CustomerClient customerClient;
    private final ProductClient productClient;
    private final OrderMapper mapper;
    private final OrderLineService orderLineService;
    private final PaymentClient paymentClient;

    @Transactional
    public Integer createOrder(@Valid OrderRequest request) {

        // 1️⃣ Check customer via OpenFeign
        var customer = this.customerClient.findCustomerById(request.customerId())
                .orElseThrow(() -> new BusinessException(
                        "Cannot create order: No Customer exists with the provided customer id"));

        // 2️⃣ Purchase products via RestTemplate
        List<PurchaseResponse> purchaseProducts;
        try {
            purchaseProducts = this.productClient.purchaseProducts(request.products());
        } catch (HttpClientErrorException.BadRequest ex) {
            throw new BusinessException("Cannot create order: " + ex.getResponseBodyAsString());
        } catch (HttpServerErrorException.InternalServerError ex) {
            throw new BusinessException("Product service error: " + ex.getResponseBodyAsString());
        } catch (RestClientException ex) {
            throw new BusinessException("Product service unavailable: " + ex.getMessage());
        }

        // 3️⃣ Map request to Order entity
        var order = mapper.toOrder(request);

        // 4️⃣ Add order lines to order
        for (PurchaseRequest purchaseRequest : request.products()) {
            order.addOrderLine(new OrderLine(
                    null, order, // id will be generated
                    purchaseRequest.productId(),
                    purchaseRequest.quantity()
            ));
        }

        // 5️⃣ Save order (cascades to order lines)
        this.repository.save(order);

        // 6️⃣ Start payment process
        var paymentRequest = new PaymentRequest(
                request.amount(),
                request.paymentMethod(),
                order.getId(),
                request.reference(),
                customer
        );
        paymentClient.requestOrderPayment(paymentRequest);

        // 7️⃣ Send order confirmation to Kafka
        orderProducer.sendOrderConfirmation(new OrderConfirmation(
                request.reference(),
                request.amount(),
                request.paymentMethod(),
                customer,
                purchaseProducts
        ));

        return order.getId();
    }

    public List<OrderResponse> findAllOrders() {
        return this.repository.findAll().stream().map(this.mapper::fromOrder).collect(Collectors.toList());
    }

    public OrderResponse findById(Integer orderId) {
        return this.repository.findById(orderId).map(this.mapper::fromOrder).orElseThrow(() -> new BusinessException("cannot find order:: No order exists with the provided order id"));
    }
}
