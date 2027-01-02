package com.dnsfilter.backend.feed;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "feeds")
public class Feed {

    @Id
    private String name;

    private String url;

    private int domainCount;

    private Instant updatedAt;

    protected Feed() {
    }

    public String getName() {
        return name;
    }

    public String getUrl() {
        return url;
    }

    public int getDomainCount() {
        return domainCount;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
