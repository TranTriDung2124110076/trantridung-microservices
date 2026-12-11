package com.example.orderservice.messaging;

import com.example.orderservice.config.RabbitMQConfig;
import com.example.orderservice.dto.message.DeliveryAssignmentMessage;
import com.example.orderservice.entity.Delivery;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Producer: gửi yêu cầu phân công giao hàng sang Assignment Service. */
@Component
public class DeliveryAssignmentProducer {
    private static final Logger log = LoggerFactory.getLogger(DeliveryAssignmentProducer.class);

    private final RabbitTemplate rabbitTemplate;

    public DeliveryAssignmentProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendAssignmentRequest(Delivery delivery) {
        DeliveryAssignmentMessage message = new DeliveryAssignmentMessage(
                delivery.getId(),
                delivery.getCustomerId(),
                delivery.getReceiverName(),
                delivery.getReceiverPhone(),
                delivery.getDeliveryAddress(),
                delivery.getWeight(),
                delivery.getServiceType() == null ? null : delivery.getServiceType().getServiceName());

        // Chỉ gửi sau khi transaction commit để Consumer chắc chắn đọc được đơn giao hàng.
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    publish(message);
                }
            });
        } else {
            publish(message);
        }
    }

    private void publish(DeliveryAssignmentMessage message) {
        try {
            rabbitTemplate.convertAndSend(RabbitMQConfig.DELIVERY_EXCHANGE,
                    RabbitMQConfig.ASSIGNMENT_ROUTING_KEY, message);
            log.info("Producer - Đã gửi yêu cầu phân công cho đơn #{}", message.deliveryId());
        } catch (AmqpException ex) {
            // Đơn vẫn được tạo (PENDING) dù RabbitMQ lỗi.
            log.error("Không gửi được yêu cầu phân công cho đơn #{}: {}", message.deliveryId(), ex.getMessage());
        }
    }
}