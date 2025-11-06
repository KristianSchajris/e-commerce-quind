package com.ecommerce.payment;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableReactiveMongoAuditing;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Payment Service Application for E-Commerce Order Management System
 * 
 * This microservice handles asynchronous payment processing with simulation,
 * implementing Clean Architecture with reactive programming patterns.
 * 
 * Key Features:
 * - Reactive payment processing simulation
 * - Event-driven communication via Kafka
 * - Retry logic with exponential backoff
 * - Clean Architecture with domain-driven design
 * - Redis caching for payment status
 * - Outbox pattern for eventual consistency
 * 
 * Architecture Layers:
 * - Domain: Payment business logic and entities
 * - Application: Payment processing use cases
 * - Infrastructure: External payment gateway simulation
 * - Interface: REST controllers for payment queries
 */
@SpringBootApplication
@EnableKafka
@EnableScheduling
@EnableR2dbcAuditing
@EnableReactiveMongoAuditing
public class PaymentServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(PaymentServiceApplication.class, args);
    }
}