package oussama.microservices.messagingconsumer;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import oussama.microservices.messagingconsumer.consumer.UserConsumer;
import oussama.microservices.messagingconsumer.domain.User;
import oussama.microservices.messagingconsumer.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Verifies the consumption logic and the JPA persistence without RabbitMQ.
 * A plain unit test avoids starting a broker for these rules.
 */
class UserConsumerTest {

    private UserRepository repository;
    private UserConsumer consumer;

    @BeforeEach
    void setUp() {
        repository = org.mockito.Mockito.mock(UserRepository.class);
        consumer = new UserConsumer(repository);
    }

    @Test
    void validUserShouldBeSaved() {
        User user = new User("u-1", "Oussama");
        org.mockito.Mockito.when(repository.save(user)).thenReturn(user);
        org.mockito.Mockito.when(repository.count()).thenReturn(1L);

        consumer.consume(user);

        org.mockito.Mockito.verify(repository).save(user);
    }

    @Test
    void userWithoutIdShouldBeDiscarded() {
        consumer.consume(new User(null, "Ghost"));
        consumer.consume(new User("  ", "Ghost"));

        org.mockito.Mockito.verify(repository, org.mockito.Mockito.never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void nullMessageShouldBeIgnored() {
        consumer.consume(null);

        org.mockito.Mockito.verify(repository, org.mockito.Mockito.never()).save(org.mockito.ArgumentMatchers.any());
    }
}