package com.tcmq.notification.jms;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcmq.notification.model.Notification;
import com.tcmq.notification.repo.NotificationRepository;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

@Component
public class NotificationListener {
    private final NotificationRepository repo;
    private final ObjectMapper mapper = new ObjectMapper();

    public NotificationListener(NotificationRepository repo) {
        this.repo = repo;
    }

    @JmsListener(destination = "notifications")
    public void onMessage(String json) {
        try {
            JsonNode node = mapper.readTree(json);
            String type = node.path("type").asText(null);
            String rule = node.path("rule").asText(null);
            String tradeId = node.path("tradeId").asText(null);
            String details = node.path("details").asText(null);

            Notification n = new Notification(type, rule, tradeId, details);
            n = repo.save(n);
            System.out.println("Saved notification: " + details + " (id=" + n.getId() + ")");
        } catch (Exception e) {
            System.err.println("Failed to save notification: " + e.getMessage());
        }
    }
}
