package com.worker.config;

import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * RabbitMQ configuration for the worker service.
 * Configures queues, exchanges, and bindings for consuming jobs and publishing status updates.
 */
@Configuration
public class RabbitMQConfig {

    // Queue names for consuming
    @Value("${rabbitmq.queue.jobs:job-queue}")
    private String jobQueue;

    // Queue names for publishing status updates
    @Value("${rabbitmq.queue.job-status-updates:job-status-update-queue}")
    private String jobStatusUpdateQueue;

    // Exchange names
    @Value("${rabbitmq.exchange.jobs:job-exchange}")
    private String jobExchange;

    @Value("${rabbitmq.exchange.status:status-exchange}")
    private String statusExchange;

    // Routing keys
    @Value("${rabbitmq.routing-key.jobs:job.submit}")
    private String jobRoutingKey;

    @Value("${rabbitmq.routing-key.status:job.status.update}")
    private String statusRoutingKey;

    // Message converter for JSON serialization
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    // RabbitTemplate for sending status updates
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(jsonMessageConverter());
        return rabbitTemplate;
    }
}
