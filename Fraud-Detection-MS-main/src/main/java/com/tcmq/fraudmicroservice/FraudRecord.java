package com.tcmq.fraudmicroservice;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

@Entity
public class FraudRecord {

    @Id
    public String tradeId;

    public String result; // PASS or FAIL
    // processing state: PENDING, IN_PROGRESS, COMPLETED, NOTIFIED, FAILED
    public String state;

    public LocalDateTime updatedAt;
}

