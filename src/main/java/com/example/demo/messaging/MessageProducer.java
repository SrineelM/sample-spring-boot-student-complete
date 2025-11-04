package com.example.demo.messaging;

import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * ============================================================================
 * MESSAGE-DRIVEN ARCHITECTURE PLACEHOLDER
 * ============================================================================
 *
 * Messaging enables asynchronous, decoupled communication between services.
 * Useful for:
 * - Long-running operations (don't block client)
 * - Inter-service communication (loose coupling)
 * - Guaranteed delivery (message persistence)
 * - Horizontal scaling (multiple consumers)
 * - Event sourcing (audit trail of all events)
 *
 * ============================================================================
 * TECHNOLOGY CHOICES
 * ============================================================================
 *
 * JMS (Java Message Service):
 * - Java standard API for messaging
 * - Point-to-point (Queue) and pub-sub (Topic) modes
 * - Brokers: ActiveMQ, WebLogic, WebSphere
 * - Good for: Traditional enterprise Java apps
 * - Spring starter: spring-boot-starter-activemq
 *
 * Kafka:
 * - Distributed streaming platform
 * - Pub-sub model (topics, consumer groups)
 * - High throughput, horizontal scaling
 * - Log-based (event replay capability)
 * - Good for: Real-time analytics, data pipelines, event sourcing
 * - Spring starter: spring-kafka
 *
 * RabbitMQ:
 * - AMQP broker
 * - Flexible routing (exchanges, queues, bindings)
 * - Moderate throughput
 * - Good for: Traditional message queues, task distribution
 * - Spring starter: spring-boot-starter-amqp
 *
 * ============================================================================
 * JMS vs KAFKA vs RABBITMQ
 * ============================================================================
 *
 *                   JMS             Kafka              RabbitMQ
 * Throughput        Moderate        Very High          Moderate
 * Latency           Low-Medium       Low                Low
 * Scalability       Fair            Excellent          Good
 * Persistence       Yes             Yes                Yes
 * Replay            No              Yes (log-based)    No
 * Topic Type        Pub-Sub         Pub-Sub            Multiple
 * Complexity        Medium          High               Medium
 * Use Case          Traditional     Real-time, big     Message queue
 *                   enterprise      data               task dist.
 * Learning curve    Easy            Medium             Easy
 *
 * ============================================================================
 * MESSAGE PATTERNS
 * ============================================================================
 *
 * Queue (Point-to-Point):
 * - One producer, multiple consumers
 * - Each message consumed by ONE consumer
 * - Use case: Task distribution, load balancing
 * - Spring: JmsTemplate.send(queue, message)
 *
 * Topic (Pub-Sub):
 * - One producer, multiple subscribers
 * - Each message received by ALL subscribers (at time of subscription)
 * - Use case: Events, notifications
 * - Spring: JmsTemplate.send(topic, message)
 *
 * Consumer Groups (Kafka):
 * - Multiple consumers in same group share messages (like queue)
 * - Multiple consumers in different groups each get all messages (like topic)
 * - Use case: Scalable consumption with replays
 *
 * ============================================================================
 * INTERVIEW QUESTIONS & ANSWERS
 * ============================================================================
 *
 * Q1: What's the difference between queue and topic?
 * A: Queue (point-to-point): One message consumed by one consumer
 *    Topic (pub-sub): One message received by all subscribers
 *    Kafka consumer groups: Hybrid behavior (group = queue-like, multiple groups = topic-like)
 *
 * Q2: Guaranteed delivery: What does it mean?
 * A: Message persisted on broker; consumer acknowledges receipt.
 *    If consumer crashes before ack, broker redelivers to another consumer.
 *    Prevents message loss.
 *
 * Q3: How to scale message consumption?
 * A: Add more consumers to same consumer group (Kafka) or queue (JMS).
 *    Broker distributes messages among consumers.
 *    Caveat: Cannot have more consumers than partitions (Kafka) or message volume decreases.
 *
 * Q4: Ordering guarantee: Can I rely on message order?
 * A: Yes, within single partition (Kafka) or queue (JMS).
 *    With multiple partitions/queues, order is NOT guaranteed across partitions.
 *    Solution: Route messages with same key to same partition.
 *
 * Q5: How to handle poison pills (unprocessable messages)?
 * A: Dead Letter Queue (DLQ): Move failed messages after retries.
 *    Consumer retrieves from DLQ, logs, and fixes (or discards).
 *
 * ============================================================================
 * PERFORMANCE CONSIDERATIONS
 * ============================================================================
 *
 * Throughput: Kafka > RabbitMQ > JMS (in general)
 * Latency: All similar if properly tuned
 * Consumer lag: Monitor consumers keeping up with producer
 * Batch size: Larger batch = higher throughput, higher latency
 * Acknowledgment strategy:
 *  - Auto-ack: Fast, risk of message loss on crash
 *  - Manual ack: Slow, guarantees, use for critical messages
 *  - Batch ack: Balance between throughput and safety
 *
 * ============================================================================
 * GETTING STARTED
 * ============================================================================
 *
 * For this project, add dependencies as needed:
 * - JMS: implementation 'org.springframework.boot:spring-boot-starter-activemq'
 * - Kafka: implementation 'org.springframework.kafka:spring-kafka'
 * - RabbitMQ: implementation 'org.springframework.boot:spring-boot-starter-amqp'
 *
 * Then implement MessageProducer and MessageConsumer using respective templates.
 *
 * ============================================================================
 */
@Component
public class MessageProducer {
    private static final Logger log = LoggerFactory.getLogger(MessageProducer.class);

    /**
     * Publish message to queue/topic
     * 
     * EXAMPLE with JMS:
     * @Autowired private JmsTemplate jmsTemplate;
     * jmsTemplate.convertAndSend("myQueue", message);
     * 
     * EXAMPLE with Kafka:
     * @Autowired private KafkaTemplate<String, String> kafkaTemplate;
     * kafkaTemplate.send("myTopic", message);
     */
    public void publishMessage(String destination, String message) {
        log.info("Publishing message to {}: {}", destination, message);
        // TODO: Implement based on chosen technology
        // For now, this is a placeholder
    }
}
