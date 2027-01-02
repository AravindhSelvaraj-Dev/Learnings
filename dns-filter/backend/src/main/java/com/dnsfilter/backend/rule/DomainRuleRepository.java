package com.dnsfilter.backend.rule;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DomainRuleRepository extends JpaRepository<DomainRule, Long> {

    List<DomainRule> findAllByOrderByDomain();

    Optional<DomainRule> findByDomain(String domain);
}
