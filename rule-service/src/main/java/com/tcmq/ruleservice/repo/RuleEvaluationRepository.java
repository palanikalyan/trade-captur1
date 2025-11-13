package com.tcmq.ruleservice.repo;

import com.tcmq.ruleservice.model.RuleEvaluation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RuleEvaluationRepository extends JpaRepository<RuleEvaluation, Long> {
}
