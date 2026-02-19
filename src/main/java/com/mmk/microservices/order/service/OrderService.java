package com.mmk.microservices.order.service;

import com.mmk.microservices.order.client.InventoryClient;
import com.mmk.microservices.order.dto.OrderRequest;
import com.mmk.microservices.order.event.OrderPlacedEvent;
import com.mmk.microservices.order.model.Order;
import com.mmk.microservices.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final InventoryClient inventoryClient;
    private final KafkaTemplate<String, OrderPlacedEvent> kafkaTemplate;


    public void placeOrder(OrderRequest orderRequest) {

        boolean inStock = inventoryClient.isInStock(orderRequest.skuCode(), orderRequest.quantity());

        if (inStock) {
            Order order = Order.builder()
                    .orderNumber(UUID.randomUUID().toString())
                    .price(orderRequest.price())
                    .skuCode(orderRequest.skuCode())
                    .quantity(orderRequest.quantity())
                    .build();
            orderRepository.save(order);

            //send message to topic 'order-placed'
            OrderPlacedEvent orderPlacedEvent = new OrderPlacedEvent();
            orderPlacedEvent.setOrderNumber(order.getOrderNumber());
            orderPlacedEvent.setEmail(orderRequest.email());

            log.info("Sending order placed event to kafka topic 'order-placed'");
            kafkaTemplate.send("order-placed", orderPlacedEvent);
            log.info("End - Sending order placed event to kafka topic 'order-placed'");

        } else {
            throw new RuntimeException("Product with skuCode %s is not in stock".formatted(orderRequest.skuCode()));
        }

    }

}
