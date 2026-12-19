package ma.lamhamdi.cqrs.command.dto;

import ma.lamhamdi.cqrs.common.model.AccountStatus;

public record UpdateAccountStatusRequest(String accountId, AccountStatus status) { }
