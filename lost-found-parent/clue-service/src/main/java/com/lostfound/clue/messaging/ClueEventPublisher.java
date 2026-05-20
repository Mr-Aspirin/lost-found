package com.lostfound.clue.messaging;

import com.lostfound.clue.config.RabbitMqTopics;
import com.lostfound.clue.dto.ClueCreatedEvent;
import com.lostfound.clue.dto.CluePublishedEvent;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class ClueEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public ClueEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishClueCreated(ClueCreatedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMqTopics.CLUE_EVENT_EXCHANGE,
                RabbitMqTopics.CLUE_CREATED_ROUTING_KEY,
                event
        );
    }

    public void publishCluePublished(CluePublishedEvent event) {
        rabbitTemplate.convertAndSend(
                RabbitMqTopics.CLUE_EVENT_EXCHANGE,
                RabbitMqTopics.CLUE_PUBLISHED_ROUTING_KEY,
                event
        );
    }
}
