package com.hacom.hacom_order_processor.smpp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import com.cloudhopper.smpp.SmppBindType;
import com.cloudhopper.smpp.SmppSession;
import com.cloudhopper.smpp.SmppSessionConfiguration;
import com.cloudhopper.smpp.impl.DefaultSmppClient;
import com.cloudhopper.smpp.pdu.SubmitSm;
import com.cloudhopper.smpp.type.Address;
import com.cloudhopper.smpp.type.RecoverablePduException;
import com.cloudhopper.smpp.type.SmppChannelException;
import com.cloudhopper.smpp.type.SmppTimeoutException;
import com.cloudhopper.smpp.type.UnrecoverablePduException;

import reactor.core.publisher.Mono;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

@Component
public class SmppClient {
    
    private static final Logger logger = LoggerFactory.getLogger(SmppClient.class);
    
    @Value("${smpp.host}")
    private String host;
    
    @Value("${smpp.port}")
    private int port;
    
    @Value("${smpp.systemId}")
    private String systemId;
    
    @Value("${smpp.password}")
    private String password;
    
    @Value("${smpp.systemType}")
    private String systemType;
    
    private DefaultSmppClient smppClient;
    private SmppSession session;
    
    @PostConstruct
    public void init() {
        try {
            smppClient = new DefaultSmppClient();
            
            SmppSessionConfiguration config = new SmppSessionConfiguration();
            config.setHost(host);
            config.setPort(port);
            config.setSystemId(systemId);
            config.setPassword(password);
            config.setSystemType(systemType);
            config.setType(SmppBindType.TRANSCEIVER);
            
            session = smppClient.bind(config, new DefaultSmppSessionHandler());
            logger.info("SMPP session established successfully");
        } catch (Exception e) {
            logger.error("Failed to initialize SMPP client", e);
        }
    }
    
    public Mono<String> sendSms(String phoneNumber, String message) {
        return Mono.fromCallable(() -> {
            if (session == null || !session.isBound()) {
                throw new IllegalStateException("SMPP session is not bound");
            }
            
            SubmitSm submitSm = new SubmitSm();
            submitSm.setSourceAddress(new Address((byte) 0x05, (byte) 0x01, "HACOM"));
            submitSm.setDestAddress(new Address((byte) 0x01, (byte) 0x01, phoneNumber));
            submitSm.setShortMessage(message.getBytes("ISO-8859-1"));
            
            try {
                session.submit(submitSm, 10000);
                return "SMS sent successfully to " + phoneNumber;
            } catch (SmppTimeoutException | SmppChannelException | 
                     UnrecoverablePduException | RecoverablePduException | 
                     InterruptedException e) {
                throw new RuntimeException("Failed to send SMS", e);
            }
        });
    }
    
    @PreDestroy
    public void destroy() {
        if (session != null) {
            session.unbind(5000);
            session.close();
            session.destroy();
        }
        
        if (smppClient != null) {
            smppClient.destroy();
        }
        
        logger.info("SMPP client destroyed");
    }
}

// Handler for SMPP session
class DefaultSmppSessionHandler extends com.cloudhopper.smpp.impl.DefaultSmppSessionHandler {
    private static final Logger logger = LoggerFactory.getLogger(DefaultSmppSessionHandler.class);
    
    @Override
    public void fireChannelUnexpectedlyClosed() {
        logger.warn("SMPP channel unexpectedly closed");
    }
}