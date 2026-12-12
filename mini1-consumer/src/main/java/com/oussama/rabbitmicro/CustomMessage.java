package com.oussama.rabbitmicro;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * Same shape as the producer message so Jackson can deserialize the JSON.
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