package com.queueapp.backend.service;

import com.queueapp.backend.dto.websocket.QueueUpdate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
public class QueueNotificationService {

    private static final Logger log = LoggerFactory.getLogger(QueueNotificationService.class);
    private static final String QUEUE_TOPIC = "/topic/queue";
    private static final String APPOINTMENT_QUEUE = "/queue/appointment";

    private final SimpMessagingTemplate messagingTemplate;

    public QueueNotificationService(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void notifyQueueUpdate(QueueUpdate update) {
        log.debug("Broadcasting queue update: {}", update);
        messagingTemplate.convertAndSend(QUEUE_TOPIC, update);
    }

    public void notifyPersonalUpdate(String queueNumber, QueueUpdate update) {
        log.debug("Sending personal update to {}: {}", queueNumber, update);
        messagingTemplate.convertAndSendToUser(queueNumber, APPOINTMENT_QUEUE, update);
    }
}
