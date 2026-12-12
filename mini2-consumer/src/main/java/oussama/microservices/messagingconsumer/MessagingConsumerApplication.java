package oussama.microservices.messagingconsumer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Mini-project 2, consumer side: listens to RabbitMQ and persists each User
 * in MySQL.
 */
@SpringBootApplication
public class MessagingConsumerApplication {

    public static void main(String[] args) {
        SpringApplication.run(MessagingConsumerApplication.class, args);
    }
}