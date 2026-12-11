package com.example.orderservice.messaging;

import com.example.orderservice.config.RabbitMQConfig;
import com.example.orderservice.dto.message.EmailMessage;
import com.example.orderservice.service.EmailService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class EmailConsumer {
    private final EmailService emailService;

    public EmailConsumer(EmailService emailService) {
        this.emailService = emailService;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE_NAME)
    public void receiveMessage(String message) throws InterruptedException {
        System.out.println("Consumer - Nhận Message: " + message);
        System.out.println("Consumer Thread: " + Thread.currentThread().getName());
        emailService.sendEmail();
    }

    @RabbitListener(queues = RabbitMQConfig.EMAIL_JSON_QUEUE)
    public void receiveJsonMessage(EmailMessage message) throws InterruptedException {
        System.out.println("Consumer - Nhận Message JSON: " + message);
        System.out.println("Gửi tới: " + message.receiverName() + " <" + message.email() + ">");
        System.out.println("Nội dung: " + message.content());
        System.out.println("Consumer Thread: " + Thread.currentThread().getName());
        emailService.sendEmail();
    }
}