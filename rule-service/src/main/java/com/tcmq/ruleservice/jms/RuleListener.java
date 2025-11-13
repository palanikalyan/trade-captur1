package com.tcmq.ruleservice.jms;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tcmq.ruleservice.dto.TradeMessage;
import com.tcmq.ruleservice.model.Rule;
import com.tcmq.ruleservice.repo.RuleRepository;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import jakarta.jms.TextMessage;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RuleListener {
    private final RuleRepository repo;
    private final com.tcmq.ruleservice.repo.RuleEvaluationRepository evalRepo;
    private final ObjectMapper mapper = new ObjectMapper();
    private final JmsTemplate jms;

    public RuleListener(RuleRepository repo, JmsTemplate jms, com.tcmq.ruleservice.repo.RuleEvaluationRepository evalRepo) {
        this.repo = repo;
        this.jms = jms;
        this.evalRepo = evalRepo;
    }

    @JmsListener(destination = "rules_requests")
    public void onMessage(Message message) {
        try {
            String json = null;
            if (message instanceof TextMessage tm) {
                json = tm.getText();
            } else {
                // try toString fallback
                json = message.getBody(String.class);
            }

            if (json == null) {
                System.err.println("Received empty JMS message");
                return;
            }

            TradeMessage t = mapper.readValue(json, TradeMessage.class);
            evaluate(t, json, message);
        } catch (JMSException jmse) {
            System.err.println("JMS error while reading message: " + jmse.getMessage());
        } catch (Exception e) {
            System.err.println("Failed to parse trade message: " + e.getMessage());
        }
    }

    private void evaluate(TradeMessage t, String rawJson, Message message) {
        List<Rule> rules = repo.findAll();
        for (Rule r : rules) {
            if (!r.isActive()) continue;
            
            boolean matched = false;
            if ("large-trade".equalsIgnoreCase(r.getName()) && t.getQuantity() > 1000) matched = true;
            // persist evaluation
            com.tcmq.ruleservice.model.RuleEvaluation ev = new com.tcmq.ruleservice.model.RuleEvaluation();
            ev.tradeId = t.getTradeId();
            ev.ruleName = r.getName();
            ev.state = "PENDING";
            evalRepo.save(ev);

            if (matched) {
                System.out.println("Rule matched: " + r.getName() + " for trade " + t.getTradeId());
                ev.matched = true;
                ev.state = "MATCHED";
                evalRepo.save(ev);
                try {
                    // build simple notification JSON
                    String notif = mapper.writeValueAsString(new java.util.HashMap<>() {{
                        put("type", "rule");
                        put("rule", r.getName());
                        put("tradeId", t.getTradeId());
                        put("details", "Rule matched: " + r.getName());
                    }});
                    jms.convertAndSend("notifications", notif, m -> {
                        m.setStringProperty("correlationId", t.getTradeId());
                        m.setStringProperty("originService", "rule-service");
                        return m;
                    });
                    ev.state = "NOTIFIED";
                    evalRepo.save(ev);
                } catch (Exception e) {
                    ev.state = "FAILED";
                    evalRepo.save(ev);
                    System.err.println("Failed to send notification: " + e.getMessage());
                }
            } else {
                ev.state = "NOT_MATCHED";
                evalRepo.save(ev);
            }
        }
    }
}
