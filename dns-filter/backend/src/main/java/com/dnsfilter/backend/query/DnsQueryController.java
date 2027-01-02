package com.dnsfilter.backend.query;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Locale;

@RestController
@RequestMapping("/api/queries")
public class DnsQueryController {

    private static final int PAGE_SIZE = 25;

    private final DnsQueryRepository repository;

    public DnsQueryController(DnsQueryRepository repository) {
        this.repository = repository;
    }

    @GetMapping
    public QueryPage search(@RequestParam(defaultValue = "") String search,
                            @RequestParam(defaultValue = "") String result,
                            @RequestParam(defaultValue = "0") int page) {
        Page<DnsQuery> found = repository.search(
                search.trim().toLowerCase(Locale.ROOT), result, PageRequest.of(Math.max(page, 0), PAGE_SIZE));
        return new QueryPage(found.getContent(), found.getTotalElements(), found.getNumber(), found.getTotalPages());
    }
}
