package com.hacom.hacom_order_processor.actor;

import java.time.OffsetDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.ReactiveMongoTemplate;

import com.hacom.hacom_order_processor.grpc.OrderResponse;
import com.hacom.hacom_order_processor.model.Order;
import com.hacom.hacom_order_processor.smpp.SmppClient;

import akka.actor.AbstractActor;
import io.grpc.stub.StreamObserver;
import reactor.core.publisher.Mono;

public class OrderProcessorActor extends AbstractActor {
    
    private static final Logger logger = LoggerFactory.getLogger(OrderProcessorActor.class);
    
    @Autowired
    private ReactiveMongoTemplate mongoTemplate;
    
    @Autowired
    private SmppClient smppClient;
    
    public static class ProcessOrder {
        public final String orderId;
        public final String customerId;
        public final String customerPhoneNumber;
        public final List<String> items;
        public final GrpcResponseWrapper responseWrapper;
        
        public ProcessOrder(String orderId, String customerId, String customerPhoneNumber, 
                          List<String> items, GrpcResponseWrapper responseWrapper) {
            this.orderId = orderId;
            this.customerId = customerId;
            this.customerPhoneNumber = customerPhoneNumber;
            this.items = items;
            this.responseWrapper = responseWrapper;
        }
    }
    
    public static class GrpcResponseWrapper {
        public final StreamObserver<OrderResponse> responseObserver;
        
        public GrpcResponseWrapper(StreamObserver<OrderResponse> responseObserver) {
            this.responseObserver = responseObserver;
        }
    }

    @Override
    public Receive createReceive() {
        return receiveBuilder()
            .match(ProcessOrder.class, this::processOrder)
            .build();
    }
    
    private void processOrder(ProcessOrder message) {
        logger.info("Processing order: {}", message.orderId);
        
        try {
            // Create order object
            Order order = new Order(
                message.orderId,
                message.customerId,
                message.customerPhoneNumber,
                "PROCESSED",
                message.items
            );
            
            // Save to MongoDB
            mongoTemplate.save(order)
                .doOnSuccess(savedOrder -> {
                    logger.info("Order saved to MongoDB: {}", savedOrder.getOrderId());
                    
                    // Send SMS
                    String smsText = "Your order " + message.orderId + " has been processed";
                    smppClient.sendSms(message.customerPhoneNumber, smsText)
                        .doOnSuccess(result -> logger.info("SMS sent for order: {}", message.orderId))
                        .doOnError(error -> logger.error("Failed to send SMS for order: {}", message.orderId, error))
                        .subscribe();
                    
                    // Send gRPC response
                    OrderResponse response = OrderResponse.newBuilder()
                        .setOrderId(message.orderId)
                        .setStatus("PROCESSED")
                        .build();
                    
                    message.responseWrapper.responseObserver.onNext(response);
                    message.responseWrapper.responseObserver.onCompleted();
                    
                    logger.info("Order processing completed: {}", message.orderId);
                })
                .doOnError(error -> {
                    logger.error("Failed to save order: {}", message.orderId, error);
                    
                    // Send error response
                    OrderResponse response = OrderResponse.newBuilder()
                        .setOrderId(message.orderId)
                        .setStatus("FAILED")
                        .build();
                    
                    message.responseWrapper.responseObserver.onNext(response);
                    message.responseWrapper.responseObserver.onCompleted();
                })
                .subscribe();
                
        } catch (Exception e) {
            logger.error("Error processing order: {}", message.orderId, e);
            
            OrderResponse response = OrderResponse.newBuilder()
                .setOrderId(message.orderId)
                .setStatus("FAILED")
                .build();
            
            message.responseWrapper.responseObserver.onNext(response);
            message.responseWrapper.responseObserver.onCompleted();
        }
    }
}