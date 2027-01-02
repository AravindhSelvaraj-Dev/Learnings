package com.dnsfilter.backend.rule;

import com.dnsfilter.backend.exception.InvalidDomainException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DomainRuleServiceTests {

    private final DomainRuleRepository repository = mock(DomainRuleRepository.class);
    private final DomainRuleService service = new DomainRuleService(repository);

    @BeforeEach
    void returnSavedRule() {
        when(repository.save(any())).thenAnswer(call -> call.getArgument(0));
    }

    @Test
    void cleansTheDomainBeforeSaving() {
        DomainRule rule = service.save(new DomainRuleRequest(" Bad-Site.COM. ", RuleAction.BLOCK));

        assertEquals("bad-site.com", rule.getDomain());
        assertEquals(RuleAction.BLOCK, rule.getAction());
    }

    @Test
    void changesTheActionOfAnExistingRule() {
        DomainRule existing = new DomainRule("example.com", RuleAction.BLOCK);
        when(repository.findByDomain("example.com")).thenReturn(Optional.of(existing));

        service.save(new DomainRuleRequest("example.com", RuleAction.ALLOW));

        assertEquals(RuleAction.ALLOW, existing.getAction());
    }

    @ParameterizedTest
    @ValueSource(strings = {"com", "https://example.com", "example.com/page", "bad site.com", ".com"})
    void rejectsInvalidDomains(String domain) {
        assertThrows(InvalidDomainException.class,
                () -> service.save(new DomainRuleRequest(domain, RuleAction.BLOCK)));
    }
}
