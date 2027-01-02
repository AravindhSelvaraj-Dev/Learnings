package com.dnsfilter.backend.query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface DnsQueryRepository extends JpaRepository<DnsQuery, Long> {

    @Query("""
            SELECT q FROM DnsQuery q
            WHERE (:search = '' OR LOCATE(:search, q.domain) > 0)
              AND (:result = '' OR q.result = :result)
            ORDER BY q.id DESC
            """)
    Page<DnsQuery> search(String search, String result, Pageable pageable);
}
