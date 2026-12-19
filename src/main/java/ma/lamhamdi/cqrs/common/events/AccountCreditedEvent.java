package ma.lamhamdi.cqrs.common.events;

import java.math.BigDecimal;

public record AccountCreditedEvent(String accountId, BigDecimal amount, String currency) { }
