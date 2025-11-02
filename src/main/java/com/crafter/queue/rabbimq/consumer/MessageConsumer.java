package com.crafter.queue.rabbimq.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class MessageConsumer {

    
    @RabbitListener(queues = "demo.queue")
    public void handleMessage(String message) {
        System.out.println(" [x] Received: " + message);
    }
    
}
