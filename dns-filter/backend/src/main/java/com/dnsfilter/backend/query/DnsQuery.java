package com.dnsfilter.backend.query;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "queries")
public class DnsQuery {

    @Id
    private Long id;

    private Instant queriedAt;

    private String client;

    private String domain;

    private String recordType;

    private String result;

    private String reason;

    private String rule;

    private Double score;

    protected DnsQuery() {
    }

    public Long getId() {
        return id;
    }

    public Instant getQueriedAt() {
        return queriedAt;
    }

    public String getClient() {
        return client;
    }

    public String getDomain() {
        return domain;
    }

    public String getRecordType() {
        return recordType;
    }

    public String getResult() {
        return result;
    }

    public String getReason() {
        return reason;
    }

    public String getRule() {
        return rule;
    }

    public Double getScore() {
        return score;
    }
}
