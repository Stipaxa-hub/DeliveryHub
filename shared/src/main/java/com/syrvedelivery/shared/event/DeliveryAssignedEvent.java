package com.syrvedelivery.shared.event;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Kafka event published by delivery-service when a courier is assigned to an order.
 * Consumed by: notification-service.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAssignedEvent {

    private UUID eventId;
    private UUID orderId;
    private UUID customerId;
    private UUID courierId;
    private String courierName;

    /** Estimated arrival time in minutes */
    private Integer etaMinutes;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm:ss")
    private LocalDateTime assignedAt;

    public static final String TOPIC = "delivery.assigned";
}
