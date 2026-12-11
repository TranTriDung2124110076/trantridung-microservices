package com.example.assignmentservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

/** Message nhận từ Delivery Service (cùng cấu trúc JSON với phía Producer). */
public record DeliveryAssignmentMessage(
        @NotNull(message = "deliveryId không được để trống") Long deliveryId,
        @NotNull(message = "customerId không được để trống") Long customerId,
        @NotBlank(message = "Tên người nhận không được để trống") String receiverName,
        @NotBlank(message = "Số điện thoại không được để trống")
        @Pattern(regexp = "^(0|\\+84)\\d{9}$", message = "Số điện thoại không hợp lệ") String receiverPhone,
        @NotBlank(message = "Địa chỉ giao hàng không được để trống") String deliveryAddress,
        @NotNull(message = "Khối lượng không được để trống")
        @DecimalMin(value = "0.0", inclusive = false, message = "Khối lượng phải lớn hơn 0") BigDecimal weight,
        String serviceName
) {
}