package ma.lamhamdi.cqrs.common.events;

import ma.lamhamdi.cqrs.common.model.AccountStatus;

public record AccountActivatedEvent(String accountId, AccountStatus status) { }
