package com.hacom.hacom_order_processor.repository;

import java.time.OffsetDateTime;

import org.springframework.data.mongodb.repository.ReactiveMongoRepository;
import org.springframework.stereotype.Repository;

import com.hacom.hacom_order_processor.model.Order;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface OrderRepository extends ReactiveMongoRepository<Order, String> {
    Mono<Order> findByOrderId(String orderId);
    Flux<Order> findByTsBetween(OffsetDateTime start, OffsetDateTime end);
}