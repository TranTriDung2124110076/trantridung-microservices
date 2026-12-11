package com.example.orderservice.dto.message;

import java.math.BigDecimal;

/** Message yêu cầu phân công giao hàng: Delivery Service (Producer) -> Assignment Service (Consumer). */
public record DeliveryAssignmentMessage(
        Long deliveryId,
        Long customerId,
        String receiverName,
        String receiverPhone,
        String deliveryAddress,
        BigDecimal weight,
        String serviceName
) {
}