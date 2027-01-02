package com.dnsfilter.backend.stats;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@RestController
@RequestMapping("/api")
public class StatsController {

    private final StatsRepository repository;

    public StatsController(StatsRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/stats")
    public Stats stats(@RequestParam(defaultValue = "UTC") String zone) {
        ZoneId zoneId = ZoneId.of(zone);
        Instant since = ZonedDateTime.now(zoneId).truncatedTo(ChronoUnit.HOURS).minusHours(23).toInstant();
        return new Stats(
                repository.totals(since),
                repository.hours(since),
                repository.topBlocked(since),
                repository.reasons(since));
    }

    @GetMapping("/detections")
    public List<Detection> detections() {
        return repository.detections(Instant.now().minus(Duration.ofDays(7)));
    }
}
