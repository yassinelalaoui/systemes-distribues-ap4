package ma.lamhamdi.cqrs.query.handlers;

import ma.lamhamdi.cqrs.common.events.AccountActivatedEvent;
import ma.lamhamdi.cqrs.common.events.AccountCreatedEvent;
import ma.lamhamdi.cqrs.common.events.AccountCreditedEvent;
import ma.lamhamdi.cqrs.common.events.AccountDebitedEvent;
import ma.lamhamdi.cqrs.common.events.AccountStatusUpdatedEvent;
import ma.lamhamdi.cqrs.common.model.OperationType;
import ma.lamhamdi.cqrs.query.dto.WatchEventQuery;
import ma.lamhamdi.cqrs.query.entities.Account;
import ma.lamhamdi.cqrs.query.entities.AccountOperation;
import ma.lamhamdi.cqrs.query.repositories.AccountOperationRepository;
import ma.lamhamdi.cqrs.query.repositories.AccountRepository;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.eventhandling.EventMessage;
import org.axonframework.queryhandling.QueryUpdateEmitter;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;
import java.time.Instant;

@Component
@Transactional
public class AccountEventHandler {
    private static final Logger log = LoggerFactory.getLogger(AccountEventHandler.class);
    private final AccountRepository accountRepository;
    private final AccountOperationRepository operationRepository;
    private final QueryUpdateEmitter queryUpdateEmitter;

    public AccountEventHandler(AccountRepository accountRepository,
                               AccountOperationRepository operationRepository,
                               QueryUpdateEmitter queryUpdateEmitter) {
        this.accountRepository = accountRepository;
        this.operationRepository = operationRepository;
        this.queryUpdateEmitter = queryUpdateEmitter;
    }

    @EventHandler
    public void on(AccountCreatedEvent event, EventMessage<?> message) {
        Account account = Account.builder()
                .id(event.accountId())
                .balance(event.initialBalance())
                .currency(event.currency())
                .status(event.status())
                .createdAt(message.getTimestamp())
                .build();
        accountRepository.save(account);
    }

    @EventHandler
    public void on(AccountActivatedEvent event) {
        updateStatus(event.accountId(), event.status());
    }

    @EventHandler
    public void on(AccountStatusUpdatedEvent event) {
        updateStatus(event.accountId(), event.status());
    }

    @EventHandler
    public void on(AccountCreditedEvent event, EventMessage<?> message) {
        Account account = getAccount(event.accountId());
        AccountOperation operation = saveOperation(account, event.amount(), event.currency(), OperationType.CREDIT, message.getTimestamp());
        account.setBalance(account.getBalance().add(event.amount()));
        accountRepository.save(account);
        publish(operation);
    }

    @EventHandler
    public void on(AccountDebitedEvent event, EventMessage<?> message) {
        Account account = getAccount(event.accountId());
        AccountOperation operation = saveOperation(account, event.amount(), event.currency(), OperationType.DEBIT, message.getTimestamp());
        account.setBalance(account.getBalance().subtract(event.amount()));
        accountRepository.save(account);
        publish(operation);
    }

    private void updateStatus(String accountId, ma.lamhamdi.cqrs.common.model.AccountStatus status) {
        Account account = getAccount(accountId);
        account.setStatus(status);
        accountRepository.save(account);
    }

    private Account getAccount(String accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalStateException("Projection impossible : compte introuvable " + accountId));
    }

    private AccountOperation saveOperation(Account account, BigDecimal amount, String currency,
                                           OperationType type, Instant timestamp) {
        return operationRepository.save(AccountOperation.builder()
                .account(account)
                .amount(amount)
                .currency(currency)
                .type(type)
                .operationDate(timestamp)
                .build());
    }

    private void publish(AccountOperation operation) {
        String accountId = operation.getAccount().getId();
        queryUpdateEmitter.emit(WatchEventQuery.class,
                query -> query.accountId().equals(accountId), operation);
        log.info("Opération {} publiée vers le suivi SSE du compte {}", operation.getId(), accountId);
    }
}
