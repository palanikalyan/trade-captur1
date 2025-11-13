package com.tcmq.ruleservice.repo;

import com.tcmq.ruleservice.model.Rule;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RuleRepository extends JpaRepository<Rule, Long> {
}
