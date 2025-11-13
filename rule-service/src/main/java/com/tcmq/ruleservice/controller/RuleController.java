package com.tcmq.ruleservice.controller;

import com.tcmq.ruleservice.model.Rule;
import com.tcmq.ruleservice.repo.RuleRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/rules")
public class RuleController {
    private final RuleRepository repo;

    public RuleController(RuleRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Rule> list() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Rule> get(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Rule> create(@RequestBody Rule r) {
        r.setCreatedAt(LocalDateTime.now());
        Rule saved = repo.save(r);
        return ResponseEntity.created(URI.create("/rules/" + saved.getId())).body(saved);
    }
}
