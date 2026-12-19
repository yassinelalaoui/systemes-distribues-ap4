package ma.lamhamdi.cqrs.command.dto;

import java.math.BigDecimal;

public record AccountOperationRequest(String accountId, BigDecimal amount, String currency) { }
