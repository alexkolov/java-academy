---
title: Why Asynchronous Messaging
minutes: 9
summary: |-
  - A **synchronous** call (REST) needs the other system to be up *now* and waits for its answer. A **message** is handed to a **broker**, which stores it until the receiver is ready – the systems are decoupled in **time**.
  - That gives **load levelling** (the queue absorbs peaks), **resilience** (a restart loses nothing) and **loose coupling** (the sender doesn't know who reacts).
  - **Queue** (point-to-point): each message is processed by exactly one of the consumers – for work items such as "book this payment". **Topic** (publish/subscribe): every subscriber gets its own copy – for events such as "claim reported".
  - Delivery guarantees: **at-most-once** (may lose), **at-least-once** (may duplicate – the usual default), **exactly-once** (only within narrow limits). Plan for duplicates: make consumers **idempotent**.
  - Ordering is guaranteed only within one queue or partition and only with one consumer at a time.
  - Use messaging when the caller doesn't need the answer right away; use a synchronous call when it does (premium quote, balance check).
quiz:
  - question: Ten claims workers listen on the queue `claims.intake`. A claim arrives. How many workers process it?
    options: [All ten, Exactly one, None until a worker asks for it by id, The first two for redundancy]
    answer: 1
    explanation: A queue is point-to-point – the broker hands each message to one consumer. That's how several instances share the work.
  - question: Fraud detection, reserving and statistics all need to know about every reported claim. Which channel fits?
    options: [One queue shared by the three services, A topic with one subscription per service, Three REST calls from the claims service, A shared database table]
    answer: 1
    explanation: With publish/subscribe, every subscriber gets its own copy. The claims service doesn't need to know who listens – a fourth subscriber can be added without changing it.
  - question: Your broker delivers at-least-once. What must the consumer that books payments handle?
    options: [Lost messages, The same message arriving twice, Messages from the future, Nothing – at-least-once means exactly once]
    answer: 1
    explanation: At-least-once means "never lost, but maybe twice", e.g. after a crash before the acknowledgement. The consumer must recognize duplicates – it must be idempotent.
---

# Why Asynchronous Messaging

So far, your services talked to each other through REST: the caller sends a request and waits for the answer. That's the right choice for many things. But much of the traffic in a bank or insurer is different: a payment file with 200,000 transfers, a claim reported through the portal on a stormy night, a policy change that ten other systems need to know about. For these, waiting is the wrong model. This chapter is about the alternative: **messages**.

## Calling versus sending

With a **synchronous** call, both systems must be up at the same moment. If the payment system is being deployed, the portal's call fails. If it is slow, the portal is slow too. Every system in the chain adds its downtime to yours.

With **asynchronous messaging**, the sender hands a message to a **message broker** – a server whose job is to store and deliver messages – and carries on. The receiver picks the message up when it is ready: a second later, or after its restart in an hour.

| Aspect | Synchronous call (REST) | Message via broker |
|---|---|---|
| Receiver must be up | Yes, right now | No – the broker keeps the message |
| Sender waits | Until the answer arrives | Only until the broker has the message |
| Result | Immediate response | Later, if at all (a reply message, an event) |
| Peak load | Hits the receiver directly | Waits in the queue |
| Who knows whom | Caller knows the URL of the receiver | Both only know the broker and the queue/topic name |

The benefits have names:

- **Decoupling in time** – sender and receiver don't need to run at the same time.
- **Load levelling** – on New Year's Eve, car insurers receive thousands of claims an hour. The queue absorbs the peak; the workers process it at their own pace.
- **Resilience** – a crash or a deployment of the receiver loses nothing. Messages wait.
- **Loose coupling** – a new system can subscribe to events without anyone changing the sender.

The price: the sender doesn't get a result, the flow is harder to follow, and you now run a broker. So don't use messaging when the caller needs the answer to continue – a premium quote on screen, a balance check before a transfer. Use it when the work can happen *later*, or when *others* need to know that something happened.

## Queues and topics

Brokers offer two kinds of channel.

A **queue** is **point-to-point**: each message is delivered to exactly **one** consumer. If five instances of the claims service listen on the same queue, they share the work – each claim is processed once, by one of them. These are called *competing consumers*. Use queues for commands and work items: "book this payment", "print this policy document".

A **topic** is **publish/subscribe**: every subscriber gets its **own copy** of every message. Use topics for events – facts about something that already happened: "claim reported", "policy cancelled". The publisher doesn't know who listens; fraud detection, reserving and statistics each subscribe independently.

The example simulates both in memory. Note that the portal finishes sending *before* any worker is running – the queue holds the claims until someone takes them:

::tryit{messaging-queue-vs-topic}

> [!NOTE]
> The words differ between products. JMS says *queue* and *topic*. RabbitMQ sends to an *exchange* that routes into queues. Kafka only has *topics*, and a *consumer group* decides whether consumers compete (same group) or each see everything (different groups). The two delivery patterns are the same everywhere.

## Delivery guarantees

Networks fail, and processes crash. The question is what happens to a message caught in the middle. The consumer **acknowledges** a message once it has processed it; only then does the broker forget it. That leaves three possible guarantees:

| Guarantee | Meaning | How it happens |
|---|---|---|
| **At-most-once** | Never twice, but may be lost | Acknowledge *before* processing – a crash loses the message |
| **At-least-once** | Never lost, but may arrive twice | Acknowledge *after* processing – a crash before the ack causes a redelivery |
| **Exactly-once** | Once and only once | Only within one system, e.g. Kafka transactions from topic to topic, or broker and database in one XA transaction |

For payments and claims, losing a message is not acceptable, so almost every real setup is **at-least-once**. That means duplicates *will* happen, and the consumer must cope: processing the same message twice must have the same effect as processing it once. Such a consumer is **idempotent** – the same idea as idempotency keys for REST `POST`s. The last lesson of this chapter shows how to build one.

> [!WARNING]
> "Exactly-once" in a product's documentation usually means exactly-once *inside that product*. As soon as your consumer writes to a database or calls another system, you are back to at-least-once plus deduplication.

**Ordering** is the other guarantee to check. A queue delivers in order – but with several competing consumers, message 2 may finish before message 1. Kafka guarantees order only within one *partition*. If order matters ("policy issued" must come before "policy cancelled"), you need one consumer per ordered stream, or a key that keeps related messages together (more on that in the Kafka lesson).

## Messaging at banks and insurers

You'll meet brokers everywhere in financial IT:

- **Payment processing** – SEPA transfers and direct debits flow through queues between the online banking front end, the payment engine and the core banking system.
- **Claims intake** – the portal, the app and the call center put claims on a queue; workers check coverage and create the case.
- **Events between core systems** – policy administration, billing, collections, commissions and the data warehouse learn about changes through events instead of nightly file transfers.
- **The mainframe** – many core banking and policy systems still run on IBM z/OS. **IBM MQ** has connected them to the rest of the world for decades; Java applications talk to it through **JMS**.
- **Event streaming** – newer platforms use **Apache Kafka** as a central event log, e.g. for fraud detection on card payments.

The next lesson shows the classic brokers – JMS (IBM MQ, ActiveMQ Artemis) and RabbitMQ – with Spring Boot. Kafka follows after that.
