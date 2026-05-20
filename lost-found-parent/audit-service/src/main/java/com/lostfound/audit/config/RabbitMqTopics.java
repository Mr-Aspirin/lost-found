package com.lostfound.audit.config;

public final class RabbitMqTopics {

    public static final String CLUE_EVENT_EXCHANGE = "lost-found.clue.exchange";
    public static final String CLUE_CREATED_QUEUE = "lost-found.audit.clue-created.queue";
    public static final String CLUE_CREATED_ROUTING_KEY = "clue.created";
    public static final String CLUE_PUBLISHED_ROUTING_KEY = "clue.published";

    private RabbitMqTopics() {
    }
}
