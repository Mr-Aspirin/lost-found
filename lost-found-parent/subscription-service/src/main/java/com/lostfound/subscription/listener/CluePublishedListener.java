package com.lostfound.subscription.listener;

import com.lostfound.subscription.config.RabbitMqTopics;
import com.lostfound.subscription.dto.CluePublishedEvent;
import com.lostfound.subscription.service.SubscriptionService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class CluePublishedListener {

    private final SubscriptionService subscriptionService;

    public CluePublishedListener(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @RabbitListener(queues = RabbitMqTopics.SUBSCRIPTION_MATCH_QUEUE)
    public void onCluePublished(CluePublishedEvent event) {
        subscriptionService.handlePublishedClue(event);
    }
}
