package com.crafter.queue.rabbimq.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.crafter.queue.rabbimq.producer.MessageProducer;


@RestController
@RequestMapping("/api")
public class MessageController {
    private final MessageProducer messageProducer;

    public MessageController(MessageProducer messageProducer) {
        this.messageProducer = messageProducer;
    }

    @PostMapping("/send")
    public String sendMessage(@RequestParam String msg) {
        messageProducer.send(msg);
        
        return "Message sent: " + msg;
    }
    
}