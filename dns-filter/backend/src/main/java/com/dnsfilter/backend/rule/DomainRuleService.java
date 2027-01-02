package com.dnsfilter.backend.rule;

import com.dnsfilter.backend.exception.InvalidDomainException;
import com.dnsfilter.backend.exception.RuleNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class DomainRuleService {

    private static final int MAX_LENGTH = 253;
    private static final Pattern DOMAIN = Pattern.compile("([a-z0-9_-]{1,63}\\.)+[a-z0-9-]{2,63}");

    private final DomainRuleRepository repository;

    public DomainRuleService(DomainRuleRepository repository) {
        this.repository = repository;
    }

    public List<DomainRule> getAll() {
        return repository.findAllByOrderByDomain();
    }

    @Transactional
    public DomainRule save(DomainRuleRequest request) {
        String domain = clean(request.domain());
        DomainRule rule = repository.findByDomain(domain)
                .orElseGet(() -> new DomainRule(domain, request.action()));
        rule.setAction(request.action());
        return repository.save(rule);
    }

    @Transactional
    public void delete(Long id) {
        DomainRule rule = repository.findById(id).orElseThrow(() -> new RuleNotFoundException(id));
        repository.delete(rule);
    }

    private String clean(String input) {
        String domain = input.trim().toLowerCase(Locale.ROOT);
        if (domain.endsWith(".")) {
            domain = domain.substring(0, domain.length() - 1);
        }
        if (domain.length() > MAX_LENGTH || !DOMAIN.matcher(domain).matches()) {
            throw new InvalidDomainException(input);
        }
        return domain;
    }
}
