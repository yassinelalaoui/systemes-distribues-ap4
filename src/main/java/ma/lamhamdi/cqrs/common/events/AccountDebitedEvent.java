package ma.lamhamdi.cqrs.common.events;

import java.math.BigDecimal;

public record AccountDebitedEvent(String accountId, BigDecimal amount, String currency) { }
