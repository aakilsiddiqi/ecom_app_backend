package com.ecommerce.order_service.service.impl;

import com.ecommerce.order_service.client.CartServiceClient;
import com.ecommerce.order_service.dto.*;
import com.ecommerce.order_service.entity.Order;
import com.ecommerce.order_service.entity.OrderItem;
import com.ecommerce.order_service.entity.OrderStatus;
import com.ecommerce.order_service.exception.OrderNotFoundException;
import com.ecommerce.order_service.kafka.KafkaProducerService;
import com.ecommerce.order_service.repo.OrderRepository;
import com.ecommerce.order_service.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final CartServiceClient cartServiceClient;
    private final KafkaProducerService kafkaProducerService;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {
        log.info("Creating order for user: {}", request.getUserId());

        // 1. Checkout Cart
        log.info("Calling cart-service to checkout cart for user: {}", request.getUserId());
        CartCheckoutResponse cartResponse = cartServiceClient.checkoutCart(request.getUserId());
        log.info("Cart checkout successful. Cart ID: {}", cartResponse.getCartId());

        // 2. Build Order
        Order order = Order.builder()
                .userId(request.getUserId())
                .cartId(cartResponse.getCartId())
                .status(OrderStatus.PLACED)
                .currency(request.getCurrency())
                .paymentMethod(request.getPaymentMethod())
                .shippingFullName(request.getShippingAddress().getFullName())
                .shippingAddressLine1(request.getShippingAddress().getAddressLine1())
                .shippingCity(request.getShippingAddress().getCity())
                .shippingState(request.getShippingAddress().getState())
                .shippingPincode(request.getShippingAddress().getPincode())
                .shippingPhone(request.getShippingAddress().getPhone())
                .build();

        // 3. Build Items and calculate total
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (OrderItemRequest itemReq : request.getItems()) {
            BigDecimal lineTotal = itemReq.getPriceAtPurchase().multiply(BigDecimal.valueOf(itemReq.getQuantity()));
            totalAmount = totalAmount.add(lineTotal);

            OrderItem item = OrderItem.builder()
                    .order(order)
                    .productId(itemReq.getProductId())
                    .variantId(itemReq.getVariantId())
                    .productName(itemReq.getProductName())
                    .variantSku(itemReq.getVariantSku())
                    .variantName(itemReq.getVariantName())
                    .thumbnailUrl(itemReq.getThumbnailUrl())
                    .priceAtPurchase(itemReq.getPriceAtPurchase())
                    .quantity(itemReq.getQuantity())
                    .lineTotal(lineTotal)
                    .build();
            order.getItems().add(item);
        }
        order.setTotalAmount(totalAmount);

        // 4. Save Order
        order = orderRepository.save(order);
        log.info("Order saved successfully with ID: {}", order.getId());

        // 5. Publish Event
        kafkaProducerService.publishOrderEvent(order, "ORDER_PLACED");

        return mapToResponse(order);
    }

    @Override
    public OrderResponse getOrderById(UUID id) {
        log.info("Fetching order by ID: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));
        return mapToResponse(order);
    }

    @Override
    public List<OrderResponse> getOrdersByUserId(UUID userId) {
        log.info("Fetching orders for user: {}", userId);
        return orderRepository.findByUserId(userId).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(UUID id, OrderStatus status) {
        log.info("Updating order status to {} for ID: {}", status, id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        order.setStatus(status);
        order = orderRepository.save(order);

        if (status == OrderStatus.CONFIRMED) {
            kafkaProducerService.publishOrderEvent(order, "ORDER_CONFIRMED");
        }

        return mapToResponse(order);
    }

    @Override
    @Transactional
    public void cancelOrder(UUID id) {
        log.info("Cancelling order ID: {}", id);
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + id));

        order.setStatus(OrderStatus.CANCELLED);
        order = orderRepository.save(order);

        kafkaProducerService.publishOrderEvent(order, "ORDER_CANCELLED");
        log.info("Order cancelled successfully");
    }

    private OrderResponse mapToResponse(Order order) {
        List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProductId())
                        .variantId(item.getVariantId())
                        .productName(item.getProductName())
                        .variantSku(item.getVariantSku())
                        .variantName(item.getVariantName())
                        .thumbnailUrl(item.getThumbnailUrl())
                        .priceAtPurchase(item.getPriceAtPurchase())
                        .quantity(item.getQuantity())
                        .lineTotal(item.getLineTotal())
                        .build())
                .collect(Collectors.toList());

        ShippingAddressDto addressDto = new ShippingAddressDto();
        addressDto.setFullName(order.getShippingFullName());
        addressDto.setAddressLine1(order.getShippingAddressLine1());
        addressDto.setCity(order.getShippingCity());
        addressDto.setState(order.getShippingState());
        addressDto.setPincode(order.getShippingPincode());
        addressDto.setPhone(order.getShippingPhone());

        return OrderResponse.builder()
                .orderId(order.getId())
                .userId(order.getUserId())
                .cartId(order.getCartId())
                .status(order.getStatus())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .paymentMethod(order.getPaymentMethod())
                .shippingAddress(addressDto)
                .items(itemResponses)
                .placedAt(order.getPlacedAt())
                .build();
    }
}
