package com.example.orderservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // ===== Lab 04 - Phần B: demo email (Default Exchange) =====
    public static final String QUEUE_NAME = "email.queue";
    public static final String EMAIL_JSON_QUEUE = "email.json.queue";

    // ===== Lab 04 - Phần C: phân công giao hàng (Delivery Service -> Assignment Service) =====
    public static final String DELIVERY_EXCHANGE = "delivery.exchange";
    public static final String ASSIGNMENT_QUEUE = "delivery.assignment.queue";
    public static final String ASSIGNMENT_ROUTING_KEY = "delivery.assign";
    public static final String DEAD_LETTER_EXCHANGE = "delivery.dlx";
    public static final String DEAD_LETTER_QUEUE = "delivery.assignment.dlq";
    public static final String DEAD_LETTER_ROUTING_KEY = "delivery.assign.failed";

    @Bean
    public Queue emailQueue() {
        return new Queue(QUEUE_NAME, true);
    }

    @Bean
    public Queue emailJsonQueue() {
        return new Queue(EMAIL_JSON_QUEUE, true);
    }

    @Bean
    public DirectExchange deliveryExchange() {
        return new DirectExchange(DELIVERY_EXCHANGE, true, false);
    }

    @Bean
    public DirectExchange deadLetterExchange() {
        return new DirectExchange(DEAD_LETTER_EXCHANGE, true, false);
    }

    @Bean
    public Queue assignmentQueue() {
        // Message bị từ chối (không hợp lệ) sẽ được chuyển sang Dead Letter Queue.
        return QueueBuilder.durable(ASSIGNMENT_QUEUE)
                .withArgument("x-dead-letter-exchange", DEAD_LETTER_EXCHANGE)
                .withArgument("x-dead-letter-routing-key", DEAD_LETTER_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue deadLetterQueue() {
        return QueueBuilder.durable(DEAD_LETTER_QUEUE).build();
    }

    @Bean
    public Binding assignmentBinding() {
        return BindingBuilder.bind(assignmentQueue()).to(deliveryExchange()).with(ASSIGNMENT_ROUTING_KEY);
    }

    @Bean
    public Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(DEAD_LETTER_ROUTING_KEY);
    }

    /** Chuyển đổi đối tượng Java <-> JSON (RabbitTemplate và @RabbitListener đều dùng bean này). */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}