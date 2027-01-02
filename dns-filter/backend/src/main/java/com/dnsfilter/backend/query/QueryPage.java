package com.dnsfilter.backend.query;

import java.util.List;

public record QueryPage(List<DnsQuery> items, long total, int page, int pages) {
}
