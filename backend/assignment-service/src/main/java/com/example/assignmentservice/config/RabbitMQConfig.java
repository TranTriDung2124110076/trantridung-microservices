package com.example.assignmentservice.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Khai báo giống Delivery Service (khai báo lặp lại là an toàn vì cấu hình giống nhau),
 * để Consumer có thể khởi động trước Producer.
 */
@Configuration
public class RabbitMQConfig {
    public static final String DELIVERY_EXCHANGE = "delivery.exchange";
    public static final String ASSIGNMENT_QUEUE = "delivery.assignment.queue";
    public static final String ASSIGNMENT_ROUTING_KEY = "delivery.assign";
    public static final String DEAD_LETTER_EXCHANGE = "delivery.dlx";
    public static final String DEAD_LETTER_QUEUE = "delivery.assignment.dlq";
    public static final String DEAD_LETTER_ROUTING_KEY = "delivery.assign.failed";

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

    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }
}