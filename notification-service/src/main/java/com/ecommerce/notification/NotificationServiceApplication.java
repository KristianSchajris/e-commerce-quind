package com.ecommerce.notification;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableReactiveMongoAuditing;
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Notification Service Application for E-Commerce Order Management System
 * 
 * This microservice handles customer notifications and audit trail,
 * implementing Clean Architecture with reactive programming patterns.
 * 
 * Key Features:
 * - Reactive notification processing
 * - Event-driven communication via Kafka
 * - Multiple delivery channels (Email, SMS, Push, In-App)
 * - Idempotency to prevent duplicate notifications
 * - Clean Architecture with domain-driven design
 * - Redis caching for notification history
 * - Template-based notification system
 * 
 * Architecture Layers:
 * - Domain: Notification business logic and entities
 * - Application: Notification processing use cases
 * - Infrastructure: External notification providers
 * - Interface: REST controllers for notification queries
 */
@SpringBootApplication
@EnableKafka
@EnableScheduling
@EnableR2dbcAuditing
@EnableReactiveMongoAuditing
public class NotificationServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationServiceApplication.class, args);
    }
}