package com.lostfound.audit.listener;

import com.lostfound.audit.config.RabbitMqTopics;
import com.lostfound.audit.dto.ClueCreatedEvent;
import com.lostfound.audit.service.AuditService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class ClueCreatedAuditListener {

    private final AuditService auditService;

    public ClueCreatedAuditListener(AuditService auditService) {
        this.auditService = auditService;
    }

    @RabbitListener(queues = RabbitMqTopics.CLUE_CREATED_QUEUE)
    public void onClueCreated(ClueCreatedEvent event) {
        auditService.createOrRefreshPendingRecord(event);
    }
}
