package com.dnsfilter.backend.stats;

import java.time.Instant;

public record Detection(String domain, double score, long count, Instant lastSeen) {
}
