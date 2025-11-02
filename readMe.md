# -------------------Step 1️⃣ Add RabbitMQ Dependency-------------------
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-amqp</artifactId>
</dependency>


# -------------------Step 2️⃣ — Run RabbitMQ (if not already running)-------------------
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management

Check dashboard → http://localhost:15672
User: guest / guest

# -------------------Step 3️⃣ — Configure Connection (optional for localhost)-------------------
If you’re running locally, Spring Boot auto-detects RabbitMQ at localhost:5672.
Otherwise, create an application.yml:
spring:
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest

# -------------------Step 4️⃣ — Create a Queue, Exchange, and Binding-------------------

package com.crafter.queue.rabbimq.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String QUEUE_NAME = "demo.queue";
    public static final String EXCHANGE_NAME = "demo.exchange";
    public static final String ROUTING_KEY = "demo.key";

    @Bean
    public Queue demoQueue() {
        return new Queue(QUEUE_NAME, true); // durable
    }

    @Bean
    public TopicExchange demoExchange() {
        return new TopicExchange(EXCHANGE_NAME);
    }
    <!-- 
    //this is one of the most important lines in RabbitMQ configuration.
    //Let’s break it down step-by-step so you understand what it really does in the architectur
    //
    In RabbitMQ, you have three core components:
    -   Producer → Exchange → Queue → Consumer
    But RabbitMQ never sends messages directly to a queue.
    //A producer always publishes messages to an exchange, and bindings define which queue(s) should receive them.
    -->
    @Bean
    public Binding demoBinding(Queue demoQueue, TopicExchange demoExchange) {
        return BindingBuilder.bind(demoQueue).to(demoExchange).with(ROUTING_KEY);
    }
}

# -------------------Step 5️⃣ — Producer (Send Messages)

package com.crafter.queue.rabbimq.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class MessageProducer {

    private final RabbitTemplate rabbitTemplate;

    public MessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void send(String message) {
        rabbitTemplate.convertAndSend("demo.exchange", "demo.key", message);
        System.out.println(" [x] Sent '" + message + "'");
    }
}

# -------------------Step 6️⃣ — Consumer (Receive Messages)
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


# -------------------Step 7️⃣ — Trigger Message Sending (Simple REST API)
package com.crafter.queue.rabbimq.controller;

import com.crafter.queue.rabbimq.producer.MessageProducer;
import org.springframework.web.bind.annotation.*;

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

# -------------------Step 8️⃣ — Run & Test -------------------
1.  Start your Spring Boot app (RabbimqApplication.java).
2.  Open RabbitMQ UI → You’ll see:
    -   demo.exchange
    -   demo.queue
    -   Binding with routing key demo.key
3. Send a message:
    POST : http://localhost:8080/api/send?msg=HelloQueue

4. ✅ You should see in console:
    -   [x] Sent 'HelloQueue'
    -   [x] Received: HelloQueue

5.  Docker port running :
    -   Docker : docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:3-management
    -   Open RabbitMQ Management UI
    -   http://localhost:15672
    -   Login: guest / guest
    -   Go to Queues tab — note it’s empty now.
