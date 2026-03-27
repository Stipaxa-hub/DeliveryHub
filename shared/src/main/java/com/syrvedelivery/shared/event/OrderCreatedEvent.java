package com.syrvedelivery.shared.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Kafka event published by order-service when a new order is created.
 * Consumed by: delivery-service, notification-service, analytics-service.
 *
 * IMPORTANT: Kafka events are part of our public API contract between services.
 * Never remove fields — only add new optional ones (backward compatibility).
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreatedEvent {

    /** Unique event ID for idempotency checks */
    private UUID eventId;

    /** The order that was created */
    private UUID orderId;

    /** Customer who placed the order */
    private UUID customerId;

    /** Syrve's own order ID (for tracking in POS) */
    private String syrveOrderId;

    /** Total price of the order */
    private BigDecimal totalAmount;

    /** Delivery address */
    private String deliveryAddress;
    private Double deliveryLatitude;
    private Double deliveryLongitude;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime createdAt;

    /** Kafka topic this event is published to */
    public static final String TOPIC = "order.created";
}
