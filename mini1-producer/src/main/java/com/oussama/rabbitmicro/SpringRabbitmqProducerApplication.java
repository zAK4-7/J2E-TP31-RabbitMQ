package com.oussama.rabbitmicro;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Mini-project 1, producer side (port 8123).
 */
@SpringBootApplication
public class SpringRabbitmqProducerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SpringRabbitmqProducerApplication.class, args);
    }
}