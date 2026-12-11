package com.example.orderservice.dto.message;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Message JSON gửi qua RabbitMQ (Lab 04 - mục 14). */
public record EmailMessage(
        @NotBlank(message = "Tên người nhận không được để trống") String receiverName,
        @NotBlank(message = "Email không được để trống") @Email(message = "Email không hợp lệ") String email,
        @NotBlank(message = "Nội dung không được để trống") String content
) {
}