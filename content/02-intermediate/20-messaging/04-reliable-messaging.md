---
title: Reliable Messaging in Practice
minutes: 10
summary: |-
  - **Dual write**: saving to the database and sending to the broker are two systems. A crash between them loses the message (or sends one for a change that was rolled back).
  - **Transactional outbox**: write the message into an `outbox` table in the *same* transaction; a relay (polling job or **CDC** with Debezium) publishes it afterwards. Result: at-least-once, never lost.
  - **Idempotent consumer**: record each processed message id in a table with a unique key, in the same transaction as the business change. A duplicate is recognized and skipped.
  - Retry **transient** errors with backoff and a limit; send **poison messages** to a dead-letter queue at once – and monitor it.
  - Messages are a contract: give them a **schema**, change it only compatibly, add a version when you must break it. Carry a **message id** and a **correlation id** in headers.
  - Test with a real broker in **Testcontainers** (or `@EmbeddedKafka`), and test duplicates and failures explicitly.

  ```java
  @Transactional
  void on(PaymentMessage message) {
      if (processed.existsById(message.messageId())) return;
      ledger.book(message.iban(), message.amount());
      processed.save(new ProcessedMessage(message.messageId()));
  }
  ```
quiz:
  - question: '`PolicyService.issue()` saves the policy and then calls `kafkaTemplate.send(...)` inside the same `@Transactional` method. The send succeeds, then the commit fails. What happens?'
    options:
      - Nothing – Spring rolls back the Kafka message too
      - Other systems receive a `PolicyIssued` event for a policy that doesn't exist
      - The event is sent again after the next commit
      - Kafka rejects the message automatically
    answer: 1
    explanation: The database transaction doesn't cover the broker. That's the dual-write problem – the transactional outbox writes the event in the same database transaction instead.
  - question: An idempotent consumer records processed message ids. When must it record the id?
    options:
      - Before processing, so that a crash can't cause a duplicate
      - In the same database transaction as the business change
      - After the broker acknowledgement
      - Only for messages that failed
    answer: 1
    explanation: If the id is recorded before or apart from the business change, a failure after recording would make the redelivery look like a duplicate – the work would never be done. In one transaction, both happen or neither does.
  - question: A consumer fails because the core banking system times out. What is the right reaction?
    options:
      - Send the message to the dead-letter queue immediately
      - Retry with a backoff and a limit, then dead-letter it
      - Drop the message
      - Retry immediately in an endless loop
    answer: 1
    explanation: A timeout is transient and will probably heal – retry, but with growing pauses so you don't overload the struggling system. Errors that can never heal, such as an invalid IBAN, go to the DLQ at once.
exercise:
  example: ex-messaging-idempotent
  title: An idempotent payment consumer
  task: |
    The broker delivers payment messages **at least once** – after a crash or a timeout, the same message may arrive again. A customer must still be credited only once.

    Complete `PaymentConsumer.handle(message)`:

    - If `processed.contains(message.messageId())`, the message is a duplicate: book nothing and return `false`.
    - Otherwise book the payment with `ledger.book(iban, amount)`, record the id with `processed.markProcessed(messageId)` and return `true`.
    - Deduplicate by **message id**, not by content – two payments of 50.00 to the same IBAN are two payments.
    - If `ledger.book(...)` throws (a blocked account), let the exception propagate and make sure the id is **not** recorded – otherwise the redelivery after the account is unblocked would be skipped.

    In a Spring application, booking and recording the id run in one `@Transactional` method; here the order of the two calls gives you the same effect.
  checks:
    books-new: A new message is booked, returns `true` and its id is recorded
    ignores-duplicate: The same message delivered twice is booked only once; the second call returns `false`
    different-ids: Two messages with different ids are both booked, even with the same amount
    retry-after-failure: A failed booking doesn't mark the message, so the redelivery books it
---

# Reliable Messaging in Practice

The broker stores your messages safely. The weak spots are at the edges: the moment your service sends, and the moment it receives. This lesson closes both gaps with patterns you'll find in almost every bank's and insurer's messaging guidelines.

## The dual-write problem

A typical service method saves something and announces it:

```java
@Transactional
public Payment book(PaymentRequest request) {
    Payment payment = payments.save(Payment.from(request));
    kafka.send("payments", payment.id(), new PaymentBooked(payment.id(), payment.amount()));
    return payment;
}
```

That's two writes into two systems, and there is no transaction across both:

- The send succeeds, then the commit fails – everyone hears about a payment that doesn't exist.
- The commit succeeds, then the application crashes before the send (or the broker is down) – the payment exists, but nobody hears about it.

Sending in a `@TransactionalEventListener` after the commit fixes the first case but not the second. Distributed XA transactions would fix both, but Kafka doesn't support them, and with IBM MQ they're slow and complex to operate. As the Spring Core lesson on events and the Transactions lesson already hinted, the standard answer is the **transactional outbox**.

## The transactional outbox

Instead of sending, write the message into an **`outbox` table** – in the **same local transaction** as the business change. Either both are committed or neither is. A separate **relay** then reads the outbox, publishes each entry to the broker and marks it as sent.

```sql
create table outbox (
    id           bigint generated always as identity primary key,
    aggregate_id varchar(40)  not null,      -- e.g. the payment id, used as the message key
    type         varchar(100) not null,      -- PaymentBooked
    payload      jsonb        not null,
    created_at   timestamp    not null default now()
);
```

::tryit{messaging-outbox}

Two ways to build the relay:

- **Polling publisher** – a `@Scheduled` job reads new rows every second, sends them and deletes them (or marks them). Simple; fine for moderate volumes. Run it on one instance only, or lock rows with `select … for update skip locked`.
- **Change data capture (CDC)** – a tool like **Debezium** reads the database's transaction log (PostgreSQL WAL, Oracle redo log) and turns every insert into the outbox into a Kafka record. No polling, low latency, but one more component to run.

**Spring Modulith** offers the pattern ready-made: its *event publication registry* stores application events in a table in the same transaction and republishes incomplete ones after a restart; its *event externalization* forwards events marked with `@Externalized` to Kafka, AMQP or JMS.

Note the comment in the example's relay: if the relay crashes after sending but before deleting, it sends the entry again. The outbox gives you **at-least-once** – never lost, but possibly duplicated. That's why the receiving side has to deal with duplicates.

## Idempotent consumers

A consumer is **idempotent** if processing the same message twice has the same effect as processing it once. Some operations are naturally idempotent – "set the address of policy KFZ-100 to …". Most interesting ones are not – "credit 250.00 EUR".

The usual technique is a **processed-message table**:

```java
@Component
class PaymentListener {
    private final ProcessedMessageRepository processed;
    private final Ledger ledger;

    PaymentListener(ProcessedMessageRepository processed, Ledger ledger) {
        this.processed = processed;
        this.ledger = ledger;
    }

    @Transactional
    @KafkaListener(topics = "payments", groupId = "ledger")
    void on(PaymentMessage message) {
        if (processed.existsById(message.messageId())) {
            return;                                      // duplicate – already booked
        }
        ledger.book(message.iban(), message.amount());
        processed.save(new ProcessedMessage(message.messageId()));
    }
}
```

The details matter:

- The id must identify the **message**, not the content: two payments of 50.00 to the same IBAN are two payments. The producer generates it (a UUID, or the outbox row id) and sends it in a header or the payload.
- Record the id **in the same transaction** as the business change. Recorded too early, a failure makes the redelivery look like a duplicate – and the money never arrives.
- Make `message_id` the **primary key**. If two instances process the same message at the same moment, the second insert fails with a unique-constraint violation, its transaction rolls back, and the redelivery is then skipped as a duplicate.
- Clean up old ids after a period that is longer than any possible redelivery.

Sometimes the business data already has a natural key – the end-to-end id of a SEPA transfer, the claim number – and a unique constraint on it does the same job.

## Retries, backoff and poison messages

Not every failure is the same. Sort them into two groups:

| Failure | Examples | Reaction |
|---|---|---|
| **Transient** | Timeout of the core system, deadlock, broker failover | Retry with **exponential backoff** (1 s, 2 s, 4 s …) and a limit |
| **Permanent** | Unparseable JSON, invalid IBAN, unknown policy number | Don't retry – dead-letter it at once |

Backoff matters: if the core banking system is overloaded, immediate retries from twenty consumers make it worse. After the last attempt, the message goes to the **dead-letter queue/topic**. A DLQ is not a bin: someone must be alerted, analyze the cause, fix it and **replay** the messages – a payment in the DLQ is money that hasn't arrived.

## Message schemas and versioning

A message format is an API, and often more consumers depend on it than on any REST endpoint – some of which you don't even know about. Treat it like one:

- Define the schema explicitly: JSON Schema, Avro or Protobuf. With Kafka, a **schema registry** (Confluent, Apicurio) stores the schemas and rejects incompatible changes.
- Change compatibly: add **optional** fields; consumers ignore fields they don't know. Don't rename, remove or change the meaning of a field.
- For a breaking change, publish a new version (`PolicyIssued.v2`, or a new topic) and run both until all consumers have moved.
- Send money as a decimal **string** (`"250.00"`) or as an amount in cents together with the currency – never as a JSON floating-point number that a consumer reads into a `double`.

## Correlation ids and headers

Asynchronous flows are hard to trace: a claim enters through the portal, passes three queues and ends in the payment system an hour later. Give every message a few headers:

- **message id** – unique per message, for deduplication;
- **correlation id** – the same for every message of one business process, copied from the incoming request to every outgoing message, and written to every log line (MDC);
- **type and version** of the payload, the **timestamp** and the **source** system.

With Micrometer Tracing, Spring propagates trace ids through `KafkaTemplate`, `JmsTemplate` and `RabbitTemplate` automatically when observation is enabled – but a business-level correlation id is still worth having for audit.

## Testing messaging code

- **Unit tests** call the listener method directly, like any other method – including the duplicate case and the failure case.
- **Integration tests** use a real broker in Docker via **Testcontainers** (`KafkaContainer`, `RabbitMQContainer`, Artemis or IBM MQ images) together with `@ServiceConnection`, which points Spring Boot at the container automatically.
- For Kafka, `spring-kafka-test` also provides **`@EmbeddedKafka`**, an in-process broker – faster to start, but not identical to production.
- Asynchronous assertions need waiting: a library such as Awaitility (`await().atMost(5, SECONDS).until(…)`) instead of `Thread.sleep`.

Now build the core of an idempotent consumer yourself in the exercise below.
