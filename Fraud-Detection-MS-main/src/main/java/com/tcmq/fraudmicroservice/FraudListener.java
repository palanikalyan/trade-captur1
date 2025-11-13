package com.tcmq.fraudmicroservice;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.stereotype.Component;

@Component
public class FraudListener {

    private final ObjectMapper mapper = new ObjectMapper();
    private final FraudRepo repo;
    private final JmsTemplate jms;

    public FraudListener(FraudRepo repo, JmsTemplate jms) {
        this.repo = repo;
        this.jms = jms;
    }

    @JmsListener(destination = "fraud_requests")
    public void handle(String json) throws Exception {

        TradeMessage msg = mapper.readValue(json, TradeMessage.class);

        System.out.println("🔍 FRAUD CHECK → " + msg.tradeId);

        // simple dummy logic
        String result = msg.quantity > 1000 ? "FAIL" : "PASS";

        FraudRecord rec = new FraudRecord();
        rec.tradeId = msg.tradeId;
        rec.state = "PENDING";
        rec.updatedAt = java.time.LocalDateTime.now();
        repo.save(rec);

        // processing
        rec.state = "IN_PROGRESS";
        repo.save(rec);

        rec.result = result;
        rec.state = "COMPLETED";
        rec.updatedAt = java.time.LocalDateTime.now();
        repo.save(rec);

        System.out.println("✅ Fraud Decision: " + result);

        // send notification with correlation header
        try {
            String notif = mapper.writeValueAsString(new java.util.HashMap<>() {{
                put("type", "fraud");
                put("rule", "fraud-check");
                put("tradeId", msg.tradeId);
                put("details", "Fraud result: " + result);
            }});
            jms.convertAndSend("notifications", notif, m -> {
                m.setStringProperty("correlationId", msg.tradeId);
                m.setStringProperty("originService", "fraud-service");
                return m;
            });

            rec.state = "NOTIFIED";
            rec.updatedAt = java.time.LocalDateTime.now();
            repo.save(rec);
        } catch (Exception e) {
            rec.state = "FAILED";
            repo.save(rec);
            System.err.println("Failed to send fraud notification: " + e.getMessage());
        }
    }
}
