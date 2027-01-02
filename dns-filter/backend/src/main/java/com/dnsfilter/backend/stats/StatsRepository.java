package com.dnsfilter.backend.stats;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Repository
public class StatsRepository {

    private final JdbcClient jdbc;

    public StatsRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    public Stats.Totals totals(Instant since) {
        return jdbc.sql("""
                        SELECT COUNT(*) AS total,
                               COUNT(*) FILTER (WHERE result = 'BLOCKED') AS blocked,
                               COUNT(*) FILTER (WHERE result = 'FLAGGED') AS flagged,
                               COUNT(DISTINCT client) AS devices
                        FROM queries
                        WHERE queried_at >= :since
                        """)
                .param("since", Timestamp.from(since))
                .query((row, index) -> new Stats.Totals(
                        row.getLong("total"), row.getLong("blocked"), row.getLong("flagged"), row.getLong("devices")))
                .single();
    }

    public List<Stats.Hour> hours(Instant since) {
        return jdbc.sql("""
                        SELECT hours.start,
                               COUNT(q.id) FILTER (WHERE q.result <> 'BLOCKED') AS answered,
                               COUNT(q.id) FILTER (WHERE q.result = 'BLOCKED') AS blocked
                        FROM generate_series(CAST(:since AS timestamptz), now(), INTERVAL '1 hour') AS hours(start)
                        LEFT JOIN queries q
                               ON q.queried_at >= hours.start
                              AND q.queried_at < hours.start + INTERVAL '1 hour'
                        GROUP BY hours.start
                        ORDER BY hours.start
                        """)
                .param("since", Timestamp.from(since))
                .query((row, index) -> new Stats.Hour(
                        row.getTimestamp("start").toInstant(), row.getLong("answered"), row.getLong("blocked")))
                .list();
    }

    public List<Stats.Count> topBlocked(Instant since) {
        return jdbc.sql("""
                        SELECT domain AS name, COUNT(*) AS count
                        FROM queries
                        WHERE queried_at >= :since AND result = 'BLOCKED'
                        GROUP BY domain
                        ORDER BY count DESC, domain
                        LIMIT 5
                        """)
                .param("since", Timestamp.from(since))
                .query(Stats.Count.class)
                .list();
    }

    public List<Stats.Count> reasons(Instant since) {
        return jdbc.sql("""
                        SELECT reason AS name, COUNT(*) AS count
                        FROM queries
                        WHERE queried_at >= :since AND result = 'BLOCKED'
                        GROUP BY reason
                        ORDER BY count DESC, reason
                        """)
                .param("since", Timestamp.from(since))
                .query(Stats.Count.class)
                .list();
    }

    public List<Detection> detections(Instant since) {
        return jdbc.sql("""
                        SELECT q.domain, MAX(q.score) AS score, COUNT(*) AS count, MAX(q.queried_at) AS last_seen
                        FROM queries q
                        WHERE q.queried_at >= :since
                          AND q.reason = 'ML'
                          AND NOT EXISTS (
                              SELECT 1 FROM domain_rules r
                              WHERE q.domain = r.domain
                                 OR right(q.domain, length(r.domain) + 1) = '.' || r.domain
                          )
                        GROUP BY q.domain
                        ORDER BY last_seen DESC
                        LIMIT 100
                        """)
                .param("since", Timestamp.from(since))
                .query((row, index) -> new Detection(
                        row.getString("domain"), row.getDouble("score"), row.getLong("count"),
                        row.getTimestamp("last_seen").toInstant()))
                .list();
    }
}
