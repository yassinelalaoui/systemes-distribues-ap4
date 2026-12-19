package ma.lamhamdi.cqrs.common.events;

import ma.lamhamdi.cqrs.common.model.AccountStatus;

public record AccountStatusUpdatedEvent(String accountId, AccountStatus status) { }
