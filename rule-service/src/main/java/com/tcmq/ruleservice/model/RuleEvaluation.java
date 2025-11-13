package com.tcmq.ruleservice.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

@Entity
public class RuleEvaluation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    public String tradeId;
    public String ruleName;
    public boolean matched;
    public String state; // PENDING, IN_PROGRESS, MATCHED, NOT_MATCHED, NOTIFIED, FAILED
    public LocalDateTime evaluatedAt = LocalDateTime.now();

    public RuleEvaluation() {}
}
