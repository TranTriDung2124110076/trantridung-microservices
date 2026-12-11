package com.example.assignmentservice.messaging;

import com.example.assignmentservice.config.RabbitMQConfig;
import com.example.assignmentservice.dto.DeliveryAssignmentMessage;
import com.example.assignmentservice.exception.BusinessException;
import com.example.assignmentservice.exception.ResourceNotFoundException;
import com.example.assignmentservice.service.AssignmentService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Consumer: nhận yêu cầu phân công từ Delivery Service. */
@Component
public class DeliveryAssignmentConsumer {
    private static final Logger log = LoggerFactory.getLogger(DeliveryAssignmentConsumer.class);

    private final AssignmentService assignmentService;

    public DeliveryAssignmentConsumer(AssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @RabbitListener(queues = RabbitMQConfig.ASSIGNMENT_QUEUE)
    public void receive(DeliveryAssignmentMessage message) {
        log.info("Consumer - Nhận message: {} (thread {})", message, Thread.currentThread().getName());
        try {
            assignmentService.assign(message);
        } catch (BusinessException | ResourceNotFoundException ex) {
            // Dữ liệu không hợp lệ: retry cũng vô ích -> reject, chuyển sang Dead Letter Queue.
            log.error("Message không hợp lệ, chuyển sang DLQ: {}", ex.getMessage());
            throw new AmqpRejectAndDontRequeueException(ex.getMessage(), ex);
        }
        // Lỗi tạm thời (vd Delivery Service tắt) ném ra ngoài -> cũng bị reject sang DLQ để xử lý lại sau.
    }
}