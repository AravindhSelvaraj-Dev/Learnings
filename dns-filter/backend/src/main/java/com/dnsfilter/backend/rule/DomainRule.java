package com.dnsfilter.backend.rule;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "domain_rules")
public class DomainRule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String domain;

    @Enumerated(EnumType.STRING)
    private RuleAction action;

    @CreationTimestamp
    private Instant createdAt;

    protected DomainRule() {
    }

    public DomainRule(String domain, RuleAction action) {
        this.domain = domain;
        this.action = action;
    }

    public Long getId() {
        return id;
    }

    public String getDomain() {
        return domain;
    }

    public RuleAction getAction() {
        return action;
    }

    public void setAction(RuleAction action) {
        this.action = action;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
