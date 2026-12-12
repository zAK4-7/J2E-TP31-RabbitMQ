package oussama.microservices.messagingconsumer.consumer;

import oussama.microservices.messagingconsumer.domain.User;
import oussama.microservices.messagingconsumer.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Consumes the User messages and persists them in MySQL.
 *
 * <p>If the userId is missing the message is discarded with a warning: the
 * producer always generates one, so a missing value means a malformed payload.</p>
 */
@Component
public class UserConsumer {

    private static final Logger log = LoggerFactory.getLogger(UserConsumer.class);

    private final UserRepository userRepository;

    public UserConsumer(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @RabbitListener(queues = "${spring.rabbitmq.queue}")
    @Transactional
    public void consume(User user) {
        if (user == null || user.getUserId() == null || user.getUserId().isBlank()) {
            log.warn("Discarding invalid user payload: {}", user);
            return;
        }
        userRepository.save(user);
        log.info("User persisted: {} -> total = {}", user, userRepository.count());
    }
}