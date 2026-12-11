package com.example.assignmentservice.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** Chỉ lấy các trường cần thiết từ Delivery Service. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record DeliveryResponse(Long id, Long customerId, String status) {
}