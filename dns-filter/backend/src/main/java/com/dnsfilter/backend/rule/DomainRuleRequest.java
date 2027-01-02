package com.dnsfilter.backend.rule;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record DomainRuleRequest(@NotBlank String domain, @NotNull RuleAction action) {
}
