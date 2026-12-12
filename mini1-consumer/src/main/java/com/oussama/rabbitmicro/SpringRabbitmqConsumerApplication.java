package com.oussama.rabbitmicro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Mini-project 1, consumer side (port 8223). No HTTP endpoint is required:
 * the component only listens to the queue.
 */
@SpringBootApplication
public class SpringRabbitmqConsumerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringRabbitmqConsumerApplication.class, args);
    }
}