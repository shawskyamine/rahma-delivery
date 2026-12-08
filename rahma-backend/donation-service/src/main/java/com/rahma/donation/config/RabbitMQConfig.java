package com.rahma.donation.config;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    @Value("${rahma.events.exchange:rahma.events}")
    private String exchangeName;

    @Bean
    public TopicExchange rahmaEventsExchange() {
        return new TopicExchange(exchangeName, true, false);
    }
}