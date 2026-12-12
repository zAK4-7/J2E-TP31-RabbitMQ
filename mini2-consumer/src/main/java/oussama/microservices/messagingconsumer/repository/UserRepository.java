package oussama.microservices.messagingconsumer.repository;

import oussama.microservices.messagingconsumer.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, String> {
}