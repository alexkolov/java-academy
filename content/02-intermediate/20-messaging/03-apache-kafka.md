---
title: Apache Kafka with Spring Boot
minutes: 10
summary: |-
  - Kafka is a distributed **log**: a **topic** is split into **partitions**, each an append-only sequence of records numbered by **offset**. Records stay for the **retention** period, even after they were read.
  - The record **key** picks the partition. Same key, same partition, same order – use the contract number or IBAN as the key when order matters.
  - A **consumer group** shares the partitions among its consumers (each partition has one owner) and commits its offsets. Different groups read independently – and a new group can replay history.
  - Spring Boot: `spring.kafka.*` properties, `KafkaTemplate.send(topic, key, value)`, `@KafkaListener(topics = …, groupId = …)`, JSON via the Jackson serializer/deserializer.
  - Errors: the `DefaultErrorHandler` retries with a back-off, a `DeadLetterPublishingRecoverer` sends failures to a **dead-letter topic**; `@RetryableTopic` adds non-blocking retry topics.
  - Kafka for event streams, replay and high volume; JMS/RabbitMQ for work queues, per-message routing and integration with existing brokers such as IBM MQ.
quiz:
  - question: All events of contract `KFZ-100` must be processed in order. What do you do?
    options:
      - Use a topic with a single partition for the whole company
      - Send them with the key `KFZ-100` so they all land in the same partition
      - Add a timestamp and sort in the consumer
      - Use a separate consumer group per contract
    answer: 1
    explanation: Kafka keeps order only within a partition. The default partitioner maps the same key to the same partition, so all events of one contract stay in order – while different contracts are spread over all partitions.
  - question: A topic has 6 partitions. The consumer group `billing` runs 8 instances. How many of them receive records?
    options: [All 8, 6 – two instances stay idle, 1, 3]
    answer: 1
    explanation: Each partition is assigned to exactly one consumer in a group. With more consumers than partitions, the extra ones get nothing. The partition count limits the parallelism of a group.
  - question: The new data warehouse needs all policy events of the last 30 days. The topic's retention is 90 days. What is the simplest approach?
    options:
      - Ask the producers to send all events again
      - Start a new consumer group that reads from the earliest offset
      - Copy the billing group's offsets
      - It's impossible – Kafka deletes records once they are consumed
    answer: 1
---

# Apache Kafka with Spring Boot

JMS brokers and RabbitMQ are built around queues: a message is delivered, acknowledged and then deleted. **Apache Kafka** works differently. It is a distributed, durable **log** – a sequence of records that consumers read at their own position. Records are not deleted when they are read. That one difference makes Kafka the standard choice for **event streaming**: many independent consumers, high volume, and the ability to read history again.

## Topics, partitions and offsets

A Kafka **topic** is split into **partitions**. Each partition is an append-only list of records, and every record gets a number – its **offset**. Partitions are spread across the brokers of a cluster and replicated, so a broker failure loses nothing.

A record has a **key**, a **value** and headers. The key decides the partition: the default partitioner hashes it, so records with the **same key always go to the same partition**. And because Kafka keeps order only *within* a partition, the key is how you get ordering where you need it. For policy events, the contract number is a natural key: "issued", "address changed", "cancelled" for `KFZ-100` arrive in that order, while other contracts are processed in parallel on other partitions.

Records stay for the topic's **retention** period – for example seven days, or forever for *compacted* topics, which keep only the latest record per key. That's why a new consumer can replay the past.

## Consumer groups

Consumers that work together form a **consumer group**, identified by a `group.id`. Kafka assigns each partition to exactly **one** consumer of the group. The group commits its **offsets** – "I have processed everything up to here" – so after a restart it continues where it stopped.

- Consumers in the **same group** share the work: queue semantics.
- **Different groups** each read every record: publish/subscribe.
- More consumers than partitions? The extra ones are idle. The partition count is the upper limit for parallelism, so choose it with growth in mind.

The example simulates a topic with three partitions, a group with two consumers and a second group that joins later:

::tryit{messaging-kafka-partitions}

Note how all `KFZ-100` events stay in one partition in the right order, how the second poll of `billing` sees only the new record, and how `data-warehouse` reads everything from offset 0.

## Spring Boot configuration

Add `spring-kafka` (in Spring Boot 4: `spring-boot-starter-kafka`). Boot configures producers, consumers and the admin client from `spring.kafka.*`:

```yaml
spring:
  kafka:
    bootstrap-servers: kafka-1.internal:9092,kafka-2.internal:9092
    producer:
      acks: all
      value-serializer: org.springframework.kafka.support.serializer.JacksonJsonSerializer
    consumer:
      group-id: billing
      auto-offset-reset: earliest
      value-deserializer: org.springframework.kafka.support.serializer.JacksonJsonDeserializer
      properties:
        "[spring.json.trusted.packages]": "de.example.policy.events"
```

`acks: all` makes the producer wait until all in-sync replicas have the record – the setting for financial data. `auto-offset-reset: earliest` tells a *new* group to start at the beginning instead of only reading new records. In Spring Boot 3 projects, the JSON classes are called `JsonSerializer` and `JsonDeserializer`. The trusted packages list protects against deserializing arbitrary classes named in a header.

Topics can be declared as `NewTopic` beans; Boot's `KafkaAdmin` creates them at startup if they don't exist. In production, topics are usually created by the platform team (or with infrastructure as code), with the right partition count and retention.

```java
@Bean
NewTopic policyEvents() {
    return TopicBuilder.name("policy-events").partitions(12).replicas(3).build();
}
```

## Producing and consuming

`KafkaTemplate` is auto-configured. Always pass a key when order or partition affinity matters:

```java
@Service
class PolicyEventPublisher {
    private final KafkaTemplate<String, PolicyEvent> kafka;

    PolicyEventPublisher(KafkaTemplate<String, PolicyEvent> kafka) {
        this.kafka = kafka;
    }

    void publish(PolicyEvent event) {
        kafka.send("policy-events", event.policyNumber(), event);   // key = contract number
    }
}
```

`send` is asynchronous and returns a `CompletableFuture<SendResult>`. If you must be sure the record arrived before you continue, wait for it (`.get(5, SECONDS)`) or handle failures in `whenComplete`.

A listener is a method with `@KafkaListener`:

```java
@Component
class BillingListener {
    @KafkaListener(topics = "policy-events", groupId = "billing", concurrency = "3")
    void on(PolicyEvent event, @Header(KafkaHeaders.RECEIVED_KEY) String policyNumber) {
        billing.apply(event);
    }
}
```

`concurrency = "3"` runs three consumers in this instance; together with other instances of the service they share the topic's partitions. By default, Spring commits the offset after the listener returns – at-least-once again.

## Errors, retries and dead-letter topics

Kafka has no per-message redelivery like JMS: the consumer reads at an offset. If one record fails, Spring's **`DefaultErrorHandler`** seeks back and retries it – by default up to 9 more times without delay – and then logs and skips it. In production you want a back-off and a **dead-letter topic**:

```java
@Bean
DefaultErrorHandler errorHandler(KafkaTemplate<Object, Object> template) {
    var recoverer = new DeadLetterPublishingRecoverer(template);   // -> "<topic>-dlt"
    var handler = new DefaultErrorHandler(recoverer, new FixedBackOff(1_000, 3));
    handler.addNotRetryableExceptions(InvalidIbanException.class);
    return handler;
}
```

Boot associates a `CommonErrorHandler` bean with the default listener container factory. Exceptions that can never heal – a deserialization error, an invalid IBAN – are marked not retryable and go straight to the dead-letter topic.

These retries are **blocking**: while one record waits, its partition doesn't move. For longer waits, `@RetryableTopic` on the listener sends a failed record to separate retry topics and processes it later, so the main partition keeps flowing. The trade-off: you lose strict ordering for retried records.

```java
@RetryableTopic(attempts = "4")
@KafkaListener(topics = "claim-events", groupId = "reserves")
void on(ClaimReported event) { … }

@DltHandler
void failed(ClaimReported event) { alerts.claimNeedsAttention(event); }
```

## Kafka, JMS or RabbitMQ?

| Need | Better fit |
|---|---|
| Many independent consumers of the same events | Kafka |
| Replay history, rebuild a read model, feed a data warehouse | Kafka |
| Very high volume (card transactions, market data) | Kafka |
| Work queue: each task once, per-message ack, DLQ out of the box | JMS broker or RabbitMQ |
| Flexible routing by message properties | RabbitMQ |
| Integration with the mainframe and existing core systems | IBM MQ via JMS |

Many companies run both: IBM MQ for transactional integration with core systems, Kafka as the event backbone between newer services.

## More in the Spring Boot reference

The Boot reference's "Messaging" section covers a few more technologies you may meet:

- **Apache Pulsar** – a log-based broker similar to Kafka, with `PulsarTemplate`, `@PulsarListener` and `spring.pulsar.*`.
- **RabbitMQ Streams** – an append-only, Kafka-like log inside RabbitMQ (`RabbitStreamTemplate`).
- **RSocket** – a binary protocol for request/response and streams over one connection, used with `RSocketRequester`.
- **WebSockets** – `spring-boot-starter-websocket` for push messages to browsers, often with STOMP, e.g. live status of a claim in the customer portal.
- **Spring Integration** – the *Enterprise Integration Patterns* (routers, splitters, adapters for files, FTP, JMS, mail) as Spring components – common for file-based interfaces with partners.
