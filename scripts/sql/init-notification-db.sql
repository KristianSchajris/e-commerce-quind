-- Notification Service Database Initialization Script
-- Database: notificationdb
-- User: notificationuser

-- Enable UUID extension
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Notifications table
CREATE TABLE notifications (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    order_id UUID NOT NULL,
    customer_id UUID NOT NULL,
    type VARCHAR(100) NOT NULL CHECK (type IN ('ORDER_CREATED', 'ORDER_CONFIRMED', 'PAYMENT_PROCESSING', 'PAYMENT_COMPLETED', 'PAYMENT_FAILED', 'ORDER_SHIPPED', 'ORDER_DELIVERED', 'ORDER_CANCELLED')),
    channel VARCHAR(50) NOT NULL CHECK (channel IN ('EMAIL', 'SMS', 'PUSH', 'IN_APP')),
    recipient VARCHAR(255) NOT NULL,
    subject VARCHAR(255),
    message TEXT NOT NULL,
    template_id VARCHAR(100),
    template_data JSONB,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'SENT', 'DELIVERED', 'FAILED', 'CANCELLED')),
    sent_at TIMESTAMP WITH TIME ZONE,
    delivered_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    correlation_id VARCHAR(255) NOT NULL,
    retry_count INTEGER DEFAULT 0 CHECK (retry_count >= 0),
    last_retry_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT
);

-- Notification delivery attempts
CREATE TABLE notification_attempts (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    notification_id UUID NOT NULL REFERENCES notifications(id) ON DELETE CASCADE,
    attempt_number INTEGER NOT NULL CHECK (attempt_number > 0),
    status VARCHAR(50) NOT NULL CHECK (status IN ('PROCESSING', 'SENT', 'DELIVERED', 'FAILED')),
    channel VARCHAR(50) NOT NULL,
    provider VARCHAR(100),
    provider_message_id VARCHAR(255),
    provider_response_code VARCHAR(10),
    provider_response_message TEXT,
    error_message TEXT,
    processing_time_ms INTEGER,
    attempted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Notification templates table
CREATE TABLE notification_templates (
    id VARCHAR(100) PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(100) NOT NULL,
    channel VARCHAR(50) NOT NULL,
    subject_template VARCHAR(255),
    body_template TEXT NOT NULL,
    variables JSONB,
    is_active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Idempotency table for notification service
CREATE TABLE processed_events (
    event_id VARCHAR(255) PRIMARY KEY,
    event_type VARCHAR(100) NOT NULL,
    processed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    correlation_id VARCHAR(255) NOT NULL
);

-- Outbox table for notification service (Outbox Pattern)
CREATE TABLE outbox_events (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    aggregate_id VARCHAR(255) NOT NULL,
    aggregate_type VARCHAR(100) NOT NULL,
    event_type VARCHAR(100) NOT NULL,
    event_data JSONB NOT NULL,
    correlation_id VARCHAR(255) NOT NULL,
    causation_id VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP WITH TIME ZONE,
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'PROCESSED', 'FAILED')),
    retry_count INTEGER DEFAULT 0 CHECK (retry_count >= 0),
    last_retry_at TIMESTAMP WITH TIME ZONE,
    error_message TEXT
);

-- Indexes for performance optimization
CREATE INDEX idx_notifications_order_id ON notifications(order_id);
CREATE INDEX idx_notifications_customer_id ON notifications(customer_id);
CREATE INDEX idx_notifications_type ON notifications(type);
CREATE INDEX idx_notifications_status ON notifications(status);
CREATE INDEX idx_notifications_created_at ON notifications(created_at);
CREATE INDEX idx_notifications_correlation_id ON notifications(correlation_id);
CREATE INDEX idx_notification_attempts_notification_id ON notification_attempts(notification_id);
CREATE INDEX idx_notification_attempts_attempted_at ON notification_attempts(attempted_at);
CREATE INDEX idx_notification_templates_type_channel ON notification_templates(type, channel);
CREATE INDEX idx_processed_events_correlation_id ON processed_events(correlation_id);
CREATE INDEX idx_outbox_events_status_created ON outbox_events(status, created_at);
CREATE INDEX idx_outbox_events_aggregate ON outbox_events(aggregate_id, aggregate_type);

-- Trigger to update updated_at timestamp
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ language 'plpgsql';

CREATE TRIGGER update_notifications_updated_at BEFORE UPDATE ON notifications
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_notification_templates_updated_at BEFORE UPDATE ON notification_templates
    FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- Insert default notification templates
INSERT INTO notification_templates (id, name, type, channel, subject_template, body_template, variables) VALUES
('order_created_email', 'Order Created Email', 'ORDER_CREATED', 'EMAIL', 
 'Order Confirmation - #{orderNumber}', 
 'Dear #{customerName}, your order #{orderNumber} has been created successfully. Total amount: #{totalAmount}. We will notify you once your order is confirmed.',
 '{"orderNumber": "string", "customerName": "string", "totalAmount": "string"}'),

('order_confirmed_email', 'Order Confirmed Email', 'ORDER_CONFIRMED', 'EMAIL',
 'Order Confirmed - #{orderNumber}',
 'Great news! Your order #{orderNumber} has been confirmed and is being prepared for shipment. Estimated delivery: #{estimatedDelivery}.',
 '{"orderNumber": "string", "estimatedDelivery": "string"}'),

('payment_completed_email', 'Payment Completed Email', 'PAYMENT_COMPLETED', 'EMAIL',
 'Payment Received - #{orderNumber}',
 'Thank you! We have received your payment of #{amount} for order #{orderNumber}. Your order will be shipped soon.',
 '{"orderNumber": "string", "amount": "string"}'),

('payment_failed_email', 'Payment Failed Email', 'PAYMENT_FAILED', 'EMAIL',
 'Payment Issue - #{orderNumber}',
 'We encountered an issue processing your payment for order #{orderNumber}. Please update your payment method or contact support.',
 '{"orderNumber": "string"}'),

('order_shipped_email', 'Order Shipped Email', 'ORDER_SHIPPED', 'EMAIL',
 'Order Shipped - #{orderNumber}',
 'Your order #{orderNumber} has been shipped! Tracking number: #{trackingNumber}. Expected delivery: #{expectedDelivery}.',
 '{"orderNumber": "string", "trackingNumber": "string", "expectedDelivery": "string"}'),

('order_cancelled_email', 'Order Cancelled Email', 'ORDER_CANCELLED', 'EMAIL',
 'Order Cancelled - #{orderNumber}',
 'Your order #{orderNumber} has been cancelled as requested. If you were charged, the refund will be processed within 3-5 business days.',
 '{"orderNumber": "string"}');

-- Sample data for development (optional)
-- INSERT INTO notifications (id, order_id, customer_id, type, channel, recipient, subject, message, status, correlation_id)
-- VALUES 
--     (uuid_generate_v4(), uuid_generate_v4(), uuid_generate_v4(), 'ORDER_CREATED', 'EMAIL', 'customer@example.com', 'Order Confirmation', 'Your order has been created', 'PENDING', uuid_generate_v4()::text),
--     (uuid_generate_v4(), uuid_generate_v4(), uuid_generate_v4(), 'ORDER_CONFIRMED', 'EMAIL', 'customer2@example.com', 'Order Confirmed', 'Your order has been confirmed', 'SENT', uuid_generate_v4()::text);

COMMIT;