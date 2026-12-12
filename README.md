# J2E-TP31 — Microservices Spring Boot avec RabbitMQ (JSON + MySQL)

TP 31 du cours *Architecture Microservices* — deux mini-projets de messagerie asynchrone avec **RabbitMQ (AMQP)**.

- **Mini-projet 1** : Producer → RabbitMQ → Consumer, messages JSON
- **Mini-projet 2** : Producer → RabbitMQ → Consumer **qui persiste en MySQL**

## Stack

`Java 17` · `Spring Boot 3.3` · `Spring AMQP` · `RabbitMQ 4 (management)` · `Spring Data JPA` · `MySQL/MariaDB` · `Lombok`

## Prérequis

```bash
# RabbitMQ : AMQP sur 5672, interface web sur 15672
docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:4-management

# Base du mini-projet 2
CREATE DATABASE testdb;
```

## Modules

| Module | Port | Rôle |
|---|---|---|
| `mini1-producer` | 8123 | `POST /publish` → topic exchange |
| `mini1-consumer` | 8223 | `@RabbitListener` → log console |
| `mini2-producer` | 8081 | `POST /api/produce` → direct exchange |
| `mini2-consumer` | 8080 | `@RabbitListener` → table `users` MySQL |

## Lancer

```bash
mvn -pl mini1-consumer spring-boot:run
mvn -pl mini1-producer spring-boot:run
mvn -pl mini2-consumer spring-boot:run   # DB_URL/DB_USER/DB_PASSWORD si besoin
mvn -pl mini2-producer spring-boot:run

mvn test
```

## Mini-projet 1 — messagerie JSON

Topologie déclarée par `MQConfig` :

| Élément | Valeur |
|---|---|
| Queue | `2ite_micro_message_queue` (durable) |
| Exchange | `2ite_micro_message_exchange` (**topic** + durable) |
| Routing key | `message_routingKey` |

```bash
curl -X POST http://localhost:8123/publish \
     -H "Content-Type: application/json" \
     -d '{"message":"je suis oussama de 2ite"}'
# Message Published
```

`CustomMessage` porte `messageId` (UUID) et `messageDate`, complétés **côté serveur**. Le
`Jackson2JsonMessageConverter` sérialise l'objet en JSON ; le consumer le désérialise et le log.

## Mini-projet 2 — messagerie + persistance MySQL

| Élément | Valeur |
|---|---|
| Exchange | `user.exchange` (**direct**) |
| Queue | `user.queue` |
| Routing key | `user.routingkey` |
| Table | `users` (`user_id` PK, `user_name`) |

```bash
curl -X POST http://localhost:8081/api/produce \
     -H "Content-Type: application/json" \
     -d '{"userId":"u-001","userName":"Oussama"}'
# user sent: User(userId=u-001, userName=Oussama)
```

Le consumer persiste le `User` ; `userId` étant la clé primaire, un message rejoué ne crée pas de doublon.

## Vérification réelle effectuée

Topologie observée via `rabbitmqctl` :

```
exchanges : 2ite_micro_message_exchange (topic), user.exchange (direct)
queues    : 2ite_micro_message_queue (1 consumer), user.queue (1 consumer)
bindings  : 2ite_micro_message_exchange -> 2ite_micro_message_queue  [message_routingKey]
            user.exchange                -> user.queue                [user.routingkey]
```

Consumer mini 1 :

```
Message received: CustomMessage(messageId=c10db09b-..., message=je suis oussama de 2ite,
                 messageDate=Sat Dec 12 11:33:50 WEST 2026)
Message received: CustomMessage(messageId=a43de659-..., message=test mini-projet 1 - message JSON, ...)
```

Consumer mini 2 + base MySQL :

```
User persisted: User(userId=u-001, userName=Oussama) -> total = 1
User persisted: User(userId=u-002, userName=Amal)    -> total = 2
```

```
+---------+-----------+
| user_id | user_name |
+---------+-----------+
| u-001   | Oussama   |
| u-002   | Amal      |
+---------+-----------+
```

## Tests

**5/5** — tests isolés, aucun broker requis :

| Classe | Tests | Vérifie |
|---|---|---|
| `UserConsumerTest` | 3 | message valide sauvegardé, userId vide ignoré, message null ignoré (Mockito) |
| `UserPersistenceTest` | 2 | `@DataJpaTest` sur H2 : pas de doublon sur le même `userId`, deux utilisateurs distincts |

## Pièges rencontrés

1. **`ClassNotFoundException: com.fasterxml.jackson.databind.json.JsonMapper`** — `Jackson2JsonMessageConverter` exige `jackson-databind`, absent du classpath sans le starter web. Ajouté explicitement dans les deux consumers.
2. **`BindingBuilder...with(...).noargs()` ne compile plus** — en Spring AMQP 3, `with()` retourne directement un `Binding`. Le `.noargs()` du support de cours est obsolète.
3. **Port 5672 vs 15672** — 5672 est le port AMQP des microservices ; 15672 n'est que l'interface web (l'énoncé le rappelle).
4. **Hibernate ne créait pas la table sur MariaDB** — mêmes métadonnées JDBC illisibles qu'au TP 11 ; contourné par `HIBERNATE_BOOT_ALLOW_JDBC_METADATA_ACCESS=false` (variable d'environnement, pas de changement de code).

Auteur : [zAK4-7](https://github.com/zAK4-7)