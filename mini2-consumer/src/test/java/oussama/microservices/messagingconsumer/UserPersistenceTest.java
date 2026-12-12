package oussama.microservices.messagingconsumer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import oussama.microservices.messagingconsumer.domain.User;
import oussama.microservices.messagingconsumer.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Persistence test isolated from RabbitMQ: only the JPA layer is loaded, so no
 * broker connection is attempted.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
class UserPersistenceTest {

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void clean() {
        userRepository.deleteAll();
    }

    @Test
    void sameUserIdShouldNotCreateADuplicateRow() {
        userRepository.save(new User("u-42", "Oussama"));
        userRepository.save(new User("u-42", "Oussama Updated"));

        assertEquals(1, userRepository.count());
        assertTrue(userRepository.findById("u-42").isPresent());
        assertEquals("Oussama Updated", userRepository.findById("u-42").orElseThrow().getUserName());
    }

    @Test
    void twoDistinctUsersShouldBeStored() {
        userRepository.save(new User("u-1", "Ali"));
        userRepository.save(new User("u-2", "Amal"));

        assertEquals(2, userRepository.count());
    }
}