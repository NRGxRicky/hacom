package com.hacom.hacom_order_processor.grpc;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;

import com.hacom.hacom_order_processor.actor.OrderProcessorActor;
import com.hacom.hacom_order_processor.config.AppConfig;

import akka.actor.ActorRef;
import akka.actor.ActorSystem;
import akka.actor.Props;
import io.grpc.stub.StreamObserver;
import net.devh.boot.grpc.server.service.GrpcService;

@GrpcService
public class OrderServiceGrpcImpl extends OrderServiceGrpc.OrderServiceImplBase {

    private static final Logger logger = LoggerFactory.getLogger(OrderServiceGrpcImpl.class);
    
    @Autowired
    private ActorSystem actorSystem;
    
    private ActorRef orderProcessorActor;

    @Autowired
    public OrderServiceGrpcImpl(ActorSystem actorSystem) {
        this.actorSystem = actorSystem;
        this.orderProcessorActor = actorSystem.actorOf(Props.create(OrderProcessorActor.class), "orderProcessor");
    }

    @Override
    public void createOrder(OrderRequest request, StreamObserver<OrderResponse> responseObserver) {
        logger.info("Received gRPC request to create order: {}", request.getOrderId());
        
        // Create response observer wrapper for Akka
        OrderProcessorActor.GrpcResponseWrapper wrapper = 
            new OrderProcessorActor.GrpcResponseWrapper(responseObserver);
        
        // Create actor message
        OrderProcessorActor.ProcessOrder message = new OrderProcessorActor.ProcessOrder(
            request.getOrderId(),
            request.getCustomerId(),
            request.getCustomerPhoneNumber(),
            request.getItemsList(),
            wrapper
        );
        
        // Send message to actor
        orderProcessorActor.tell(message, ActorRef.noSender());
        
        logger.debug("Order processing message sent to actor for order: {}", request.getOrderId());
    }
}