package oussama.microservices.messagingconsumer.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.io.Serializable;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * User received from RabbitMQ and persisted in the "users" table.
 *
 * <p>The producer generates the userId, so it is used directly as the primary
 * key: receiving the same message twice does not duplicate the row.</p>
 */
@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class User implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    private String userId;

    private String userName;
}