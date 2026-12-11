package com.example.orderservice.messaging;

import com.example.orderservice.config.RabbitMQConfig;
import com.example.orderservice.dto.message.EmailMessage;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class EmailProducer {
    private final RabbitTemplate rabbitTemplate;

    public EmailProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /** Gửi message dạng String (mục 6). */
    public void sendMessage(String message) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.QUEUE_NAME, message);
        System.out.println("Producer - Đã gửi Message: " + message);
    }

    /** Gửi message dạng JSON (mục 14). */
    public void sendMessage(EmailMessage message) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.EMAIL_JSON_QUEUE, message);
        System.out.println("Producer - Đã gửi Message JSON: " + message);
    }
}