package ma.lamhamdi.cqrs.command.dto;

import java.math.BigDecimal;

public record AddAccountRequest(BigDecimal initialBalance, String currency) { }
