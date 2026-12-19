package ma.lamhamdi.cqrs.query.handlers;

import ma.lamhamdi.cqrs.query.dto.GetAccountStatementQuery;
import ma.lamhamdi.cqrs.query.dto.GetAccountByIdQuery;
import ma.lamhamdi.cqrs.query.dto.GetAllAccountsQuery;
import ma.lamhamdi.cqrs.query.dto.WatchEventQuery;
import ma.lamhamdi.cqrs.query.entities.Account;
import ma.lamhamdi.cqrs.query.entities.AccountOperation;
import ma.lamhamdi.cqrs.query.repositories.AccountOperationRepository;
import ma.lamhamdi.cqrs.query.repositories.AccountRepository;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class AccountQueryHandler {
    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;

    public AccountQueryHandler(AccountRepository accountRepository, AccountOperationRepository operationRepository) {
        this.accountRepository = accountRepository;
        this.operationRepository = operationRepository;
    }

    @QueryHandler
    public List<Account> handle(GetAllAccountsQuery query) {
        return accountRepository.findAll();
    }

    @QueryHandler
    public Account handle(GetAccountByIdQuery query) {
        return accountRepository.findById(query.accountId())
                .orElseThrow(() -> new IllegalArgumentException("Compte introuvable : " + query.accountId()));
    }

    @QueryHandler
    public List<AccountOperation> handleStatement(GetAccountStatementQuery query) {
        return operationRepository.findByAccount_IdOrderByOperationDateDesc(query.accountId());
    }

    @QueryHandler
    public AccountOperation handle(WatchEventQuery query) {
        return AccountOperation.empty();
    }
}
