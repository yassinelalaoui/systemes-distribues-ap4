package ma.lamhamdi.cqrs.command.commands;

import ma.lamhamdi.cqrs.common.model.AccountStatus;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

public record UpdateAccountStatusCommand(@TargetAggregateIdentifier String accountId, AccountStatus status) { }
