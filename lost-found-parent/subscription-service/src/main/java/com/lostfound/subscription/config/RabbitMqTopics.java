package com.lostfound.subscription.config;

public final class RabbitMqTopics {

    public static final String CLUE_EVENT_EXCHANGE = "lost-found.clue.exchange";
    public static final String CLUE_PUBLISHED_ROUTING_KEY = "clue.published";
    public static final String SUBSCRIPTION_MATCH_QUEUE = "lost-found.subscription.clue-published.queue";

    private RabbitMqTopics() {
    }
}
