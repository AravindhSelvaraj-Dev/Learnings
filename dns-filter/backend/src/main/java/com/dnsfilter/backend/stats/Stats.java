package com.dnsfilter.backend.stats;

import java.time.Instant;
import java.util.List;

public record Stats(Totals totals, List<Hour> hours, List<Count> topBlocked, List<Count> reasons) {

    public record Totals(long total, long blocked, long flagged, long devices) {
    }

    public record Hour(Instant start, long answered, long blocked) {
    }

    public record Count(String name, long count) {
    }
}
