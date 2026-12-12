package com.oussama.rabbitmicro;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * Consumes every message of the queue and logs it.
 */
@Component
public class MessageListener {

    private static final Logger log = LoggerFactory.getLogger(MessageListener.class);

    @RabbitListener(queues = MQConfig.QUEUE)
    public void listener(CustomMessage message) {
        log.info("Message received: {}", message);
    }
}