package ma.lamhamdi.cqrs.common.events;

import ma.lamhamdi.cqrs.common.model.AccountStatus;
import java.math.BigDecimal;

public record AccountCreatedEvent(String accountId, BigDecimal initialBalance, String currency, AccountStatus status) { }
