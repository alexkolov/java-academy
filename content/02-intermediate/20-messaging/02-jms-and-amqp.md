---
title: JMS and AMQP with Spring Boot
minutes: 10
summary: |-
  - **JMS** (Jakarta Messaging) is the standard Java API for brokers such as **IBM MQ** and **ActiveMQ Artemis**. Spring Boot auto-configures the `ConnectionFactory` from `spring.artemis.*` (IBM MQ: its own starter, `ibm.mq.*`).
  - Send with `JmsClient` (Spring Framework 7) or the classic `JmsTemplate`; receive with `@JmsListener(destination = "…")`. A `MessageConverter` bean turns records into JSON and back.
  - **RabbitMQ** speaks **AMQP**: producers send to an **exchange**, which routes into **queues** via **bindings** and routing keys. Use `RabbitTemplate` / `AmqpTemplate` and `@RabbitListener`; configure with `spring.rabbitmq.*`.
  - The listener container acknowledges a message when your method returns and has it **redelivered** when it throws. Boot's default JMS listener container is **transacted**.
  - A message that keeps failing (a **poison message**) must end up in a **dead-letter queue** after a few attempts – otherwise it blocks or loops forever.

  ```java
  @JmsListener(destination = "payments.incoming")
  void on(PaymentOrder order) {
      payments.book(order);   // exception -> rollback -> redelivery
  }
  ```
quiz:
  - question: A `@JmsListener` method throws an exception. What happens with Spring Boot's default listener container?
    options:
      - The message is deleted
      - The session is rolled back and the broker redelivers the message
      - Spring retries the method in an endless loop in the same thread without involving the broker
      - The application stops
    answer: 1
    explanation: Boot's default JMS listener container is transacted. An exception rolls back the receive, so the broker delivers the message again – up to its redelivery limit, then to the dead-letter queue.
  - question: In RabbitMQ, where does a producer send a message?
    options: [Directly to a consumer, To an exchange that routes it to queues by bindings, To a partition, To a database table]
    answer: 1
  - question: Why should a payment that can never be booked (an invalid IBAN) go to a dead-letter queue?
    options:
      - So that it is retried faster
      - So that it doesn't block or loop forever, while staying available for analysis and replay
      - Because dead-letter queues are encrypted
      - To delete it automatically
    answer: 1
---

# JMS and AMQP with Spring Boot

Messaging in Java began with **JMS** – today *Jakarta Messaging*, `jakarta.jms`. It is a standard API, like JDBC for databases: your code talks to interfaces, and a driver from the broker vendor does the rest. That's why JMS is still the standard way to reach **IBM MQ**, the broker in almost every German bank and insurer with a mainframe. The second family is **AMQP**, the protocol of **RabbitMQ**. Spring supports both with the same programming model: a template or client to send, an annotated method to receive.

## Connecting to a JMS broker

Spring Boot auto-configures a JMS `ConnectionFactory` when it finds a supported broker client on the classpath. For **ActiveMQ Artemis**, add `spring-boot-starter-artemis` and set:

```properties
spring.artemis.mode=native
spring.artemis.broker-url=tcp://mq.internal:61616
spring.artemis.user=claims-service
spring.artemis.password=${ARTEMIS_PASSWORD}
```

For **IBM MQ**, IBM publishes its own starter (`com.ibm.mq:mq-jms-spring-boot-starter`) with properties such as `ibm.mq.queue-manager`, `ibm.mq.channel` and `ibm.mq.conn-name`. On an application server, Boot looks up the `ConnectionFactory` in JNDI instead.

Boot wraps the connection factory in a `CachingConnectionFactory`, so sessions and producers are reused (`spring.jms.cache.*`). Opening a connection to a broker is expensive – don't do it per message.

## Sending messages

Spring Framework 7 (Spring Boot 4) adds **`JmsClient`**, a fluent API in the style of `RestClient` and `JdbcClient`. Boot auto-configures it:

```java
@Service
class PaymentGateway {
    private final JmsClient jms;

    PaymentGateway(JmsClient jms) {
        this.jms = jms;
    }

    void submit(PaymentOrder order) {
        jms.destination("payments.incoming").send(order);
    }
}
```

In Spring Boot 3 projects – most code you'll see today – you use **`JmsTemplate`** instead: `jmsTemplate.convertAndSend("payments.incoming", order)`. Both use a `MessageConverter` to turn the object into a JMS message.

By default that converter only handles strings, bytes and maps. For records, register a JSON converter as a bean; Boot picks it up for both sending and receiving:

```java
@Bean
MessageConverter jsonConverter() {
    var converter = new JacksonJsonMessageConverter();   // Boot 3: MappingJackson2MessageConverter
    converter.setTargetType(MessageType.TEXT);
    converter.setTypeIdPropertyName("_type");
    return converter;
}
```

JSON as text is easy to read in the broker's console and doesn't tie the receiver to your Java classes. With the mainframe you'll often get fixed-length records or XML instead – then the converter is yours to write.

## Receiving messages

Annotate a method of any bean with `@JmsListener`. Boot creates a **listener container** that connects to the broker, waits for messages, converts them and calls your method:

```java
@Component
class PaymentListener {
    private final PaymentService payments;

    PaymentListener(PaymentService payments) {
        this.payments = payments;
    }

    @JmsListener(destination = "payments.incoming", concurrency = "3-10")
    void on(PaymentOrder order) {
        payments.book(order);
    }
}
```

`concurrency = "3-10"` starts between three and ten consumers on the queue – competing consumers inside one application. Each runs on its own thread, so the listener must be stateless, like every singleton.

What happens with errors is the important part. Boot's default listener container is **transacted**: receiving the message is part of a JMS transaction. If your method returns normally, the transaction commits and the broker deletes the message. If it throws, the transaction rolls back and the broker delivers the message **again**. That is at-least-once delivery in practice. If your method is also `@Transactional` with a database, the database work and the acknowledgement are close together – but they are still two resources, so a crash between the two commits can cause a duplicate. True atomicity needs a JTA/XA transaction manager, which many banks avoid because of its cost; idempotent consumers are the common answer.

## Poison messages and dead-letter queues

Some messages can never succeed – an IBAN with a wrong check digit, JSON that doesn't parse. Without a limit, such a **poison message** is redelivered forever and blocks the messages behind it. Every broker therefore has a **dead-letter queue (DLQ)**: after a number of failed deliveries, the message is moved there.

- **ActiveMQ Artemis**: the address settings `max-delivery-attempts` (default 10) and `dead-letter-address` (often `DLQ`).
- **IBM MQ**: each queue has a *backout queue* (`BOQNAME`) and a *backout threshold* (`BOTHRESH`). When a message's backout count reaches the threshold, IBM's JMS client moves it to the backout queue (or, if none is set, to the queue manager's dead-letter queue).
- **RabbitMQ**: a queue argument `x-dead-letter-exchange` names the exchange that receives rejected messages.

The example shows what the listener container and broker do for you: acknowledge, redeliver, and give up after three attempts:

::tryit{messaging-dead-letter}

Look at the poison message: all three attempts fail the same way. Retrying makes sense for *transient* errors – a database timeout, a locked row. For errors that can never go away, retrying only wastes time; send the message to the DLQ at once. Someone must monitor the DLQ: in a bank, a payment in a DLQ is money that hasn't arrived.

## RabbitMQ and AMQP

RabbitMQ adds one concept: producers don't send to a queue but to an **exchange**. The exchange routes each message, based on its **routing key**, to the queues **bound** to it:

| Exchange type | Routes to |
|---|---|
| `direct` | Queues whose binding key equals the routing key |
| `topic` | Queues whose binding pattern matches, e.g. `claims.*.reported` |
| `fanout` | All bound queues – publish/subscribe |

Add `spring-boot-starter-amqp` and configure the connection:

```properties
spring.rabbitmq.host=rabbit.internal
spring.rabbitmq.port=5672
spring.rabbitmq.username=claims-service
spring.rabbitmq.password=${RABBIT_PASSWORD}
```

Declare queues, exchanges and bindings as beans – Spring AMQP creates them on the broker at startup if they don't exist:

```java
@Configuration
class ClaimsMessaging {
    @Bean
    TopicExchange claimsExchange() {
        return new TopicExchange("claims");
    }

    @Bean
    Queue fraudQueue() {
        return QueueBuilder.durable("fraud.claims")
                .deadLetterExchange("claims.dlx")
                .build();
    }

    @Bean
    Binding fraudBinding(Queue fraudQueue, TopicExchange claimsExchange) {
        return BindingBuilder.bind(fraudQueue).to(claimsExchange).with("claims.*.reported");
    }
}
```

Sending and receiving look just like JMS:

```java
rabbitTemplate.convertAndSend("claims", "claims.motor.reported", new ClaimReported("CL-1", "KFZ-100", amount));

@RabbitListener(queues = "fraud.claims")
void on(ClaimReported claim) { … }
```

A `MessageConverter` bean (for JSON: `JacksonJsonMessageConverter`, in Boot 3 `Jackson2JsonMessageConverter`) is used by the auto-configured template. For errors, Spring AMQP behaves differently from JMS: without retry configuration, a failed message is **requeued** and redelivered indefinitely. Enable listener retries (`spring.rabbitmq.listener.simple.retry.enabled=true`, with `max-retries` – default 3; Boot 3 used `max-attempts` – and backoff) – once they are exhausted, the message is rejected and the broker sends it to the dead-letter exchange. Throw `AmqpRejectAndDontRequeueException` to skip the retries for errors that can't heal.

> [!TIP]
> Which broker you use is rarely your choice as a consultant – it's an enterprise decision. Expect IBM MQ near the mainframe, Artemis inside Java EE/Jakarta EE landscapes, RabbitMQ in newer service platforms and Kafka for event streaming. Because Spring's model is the same for all of them, your listener code barely changes.
