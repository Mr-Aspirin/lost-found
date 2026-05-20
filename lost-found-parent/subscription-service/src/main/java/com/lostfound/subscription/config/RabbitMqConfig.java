package com.lostfound.subscription.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMqConfig {

    @Bean
    public TopicExchange clueEventExchange() {
        return new TopicExchange(RabbitMqTopics.CLUE_EVENT_EXCHANGE, true, false);
    }

    @Bean
    public Queue cluePublishedSubscriptionQueue() {
        return new Queue(RabbitMqTopics.SUBSCRIPTION_MATCH_QUEUE, true);
    }

    @Bean
    public Binding cluePublishedSubscriptionBinding(Queue cluePublishedSubscriptionQueue, TopicExchange clueEventExchange) {
        return BindingBuilder.bind(cluePublishedSubscriptionQueue)
                .to(clueEventExchange)
                .with(RabbitMqTopics.CLUE_PUBLISHED_ROUTING_KEY);
    }

    @Bean
    public MessageConverter rabbitMessageConverter(ObjectMapper objectMapper) {
        return new Jackson2JsonMessageConverter(objectMapper);
    }
}
