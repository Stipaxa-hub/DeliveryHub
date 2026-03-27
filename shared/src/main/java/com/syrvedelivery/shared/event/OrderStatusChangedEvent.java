package com.syrvedelivery.shared.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Kafka event published when an order changes status.
 * Consumed by: delivery-service, notification-service, analytics-service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderStatusChangedEvent {

    private UUID eventId;
    private UUID orderId;
    private UUID customerId;

    private String previousStatus;
    private String newStatus;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime changedAt;

    public static final String TOPIC = "order.status.changed";
}
