package com.example.assignmentservice.dto;

import com.example.assignmentservice.entity.Assignment;

import java.time.LocalDateTime;

public record AssignmentResponse(
        Long id,
        Long deliveryId,
        String shipperName,
        String receiverName,
        String receiverPhone,
        String deliveryAddress,
        String status,
        LocalDateTime assignedAt
) {
    public static AssignmentResponse fromEntity(Assignment a) {
        return new AssignmentResponse(a.getId(), a.getDeliveryId(), a.getShipperName(), a.getReceiverName(),
                a.getReceiverPhone(), a.getDeliveryAddress(), a.getStatus(), a.getAssignedAt());
    }
}