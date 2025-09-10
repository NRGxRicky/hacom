package com.hacom.hacom_order_processor.controller;

import java.time.OffsetDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.hacom.hacom_order_processor.model.Order;
import com.hacom.hacom_order_processor.repository.OrderRepository;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
public class OrderController {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderController.class);
    private final Counter orderQueryCounter;
    
    @Autowired
    private OrderRepository orderRepository;
    
    public OrderController(MeterRegistry registry) {
        this.orderQueryCounter = Counter.builder("order.query.count")
            .description("Number of order queries")
            .register(registry);
    }
    
    @GetMapping("/orders/{orderId}")
    public Mono<Order> getOrderStatus(@PathVariable String orderId) {
        logger.info("Querying status for order: {}", orderId);
        orderQueryCounter.increment();
        return orderRepository.findByOrderId(orderId);
    }
    
    @GetMapping("/orders")
    public Flux<Order> getOrdersByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime end) {
        
        logger.info("Querying orders between {} and {}", start, end);
        orderQueryCounter.increment();
        return orderRepository.findByTsBetween(start, end);
    }
}