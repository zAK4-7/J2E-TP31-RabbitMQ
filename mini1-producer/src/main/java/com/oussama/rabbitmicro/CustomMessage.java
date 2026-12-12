package com.oussama.rabbitmicro;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Message exchanged through RabbitMQ (serialized as JSON).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class CustomMessage {

    private String messageId;

    private String message;

    private Date messageDate;
}