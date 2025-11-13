package com.tcmq.notification.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

@Entity
public class Notification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String type;
    private String rule;
    private String tradeId;
    private String details;
    private LocalDateTime createdAt = LocalDateTime.now();
    private String state; // RECEIVED, PERSISTED, DELIVERED, FAILED

    public Notification() {}

    public Notification(String type, String rule, String tradeId, String details) {
        this.type = type;
        this.rule = rule;
        this.tradeId = tradeId;
        this.details = details;
        this.createdAt = LocalDateTime.now();
        this.state = "PERSISTED";
    }

    public Long getId() { return id; }
    public String getType() { return type; }
    public String getRule() { return rule; }
    public String getTradeId() { return tradeId; }
    public String getDetails() { return details; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public String getState() { return state; }
}
