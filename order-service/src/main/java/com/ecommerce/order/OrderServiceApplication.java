package com.ecommerce.order;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableReactiveMongoAuditing;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Order Service Application for E-Commerce Order Management System
 * 
 * This microservice handles the core business logic for order management,
 * implementing Clean Architecture with reactive programming patterns.
 * 
 * Key Features:
 * - Reactive programming with Spring WebFlux
 * - Clean Architecture with domain-driven design
 * - Event-driven communication via Kafka
 * - CQRS pattern for command/query separation
 * - Event sourcing for audit trail
 * - Redis caching for performance
 * 
 * Architecture Layers:
 * - Domain: Business logic and entities
 * - Application: Use cases and services
 * - Infrastructure: External integrations
 * - Interface: REST controllers and DTOs
 */
@SpringBootApplication
@EnableKafka
@EnableScheduling
@EnableR2dbcAuditing
@EnableReactiveMongoAuditing
public class OrderServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}