package ma.lamhamdi.cqrs.command.aggregates;

import ma.lamhamdi.cqrs.command.commands.AddAccountCommand;
import ma.lamhamdi.cqrs.command.commands.CreditAccountCommand;
import ma.lamhamdi.cqrs.command.commands.DebitAccountCommand;
import ma.lamhamdi.cqrs.command.commands.UpdateAccountStatusCommand;
import ma.lamhamdi.cqrs.common.events.AccountActivatedEvent;
import ma.lamhamdi.cqrs.common.events.AccountCreatedEvent;
import ma.lamhamdi.cqrs.common.events.AccountCreditedEvent;
import ma.lamhamdi.cqrs.common.events.AccountDebitedEvent;
import ma.lamhamdi.cqrs.common.events.AccountStatusUpdatedEvent;
import ma.lamhamdi.cqrs.common.model.AccountStatus;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

import java.math.BigDecimal;

@Aggregate
public class AccountAggregate {
    @AggregateIdentifier
    private String accountId;
    private BigDecimal balance;
    private AccountStatus status;

    protected AccountAggregate() { }

    @CommandHandler
    public AccountAggregate(AddAccountCommand command) {
        if (command.initialBalance() == null || command.initialBalance().signum() < 0) {
            throw new IllegalArgumentException("Le solde initial doit être positif ou nul.");
        }
        if (command.currency() == null || command.currency().isBlank()) {
            throw new IllegalArgumentException("La devise est obligatoire.");
        }
        AggregateLifecycle.apply(new AccountCreatedEvent(command.accountId(), command.initialBalance(), command.currency().toUpperCase(), AccountStatus.CREATED));
        AggregateLifecycle.apply(new AccountActivatedEvent(command.accountId(), AccountStatus.ACTIVATED));
    }

    @CommandHandler
    public void handle(CreditAccountCommand command) {
        ensureActivated();
        ensurePositive(command.amount());
        AggregateLifecycle.apply(new AccountCreditedEvent(accountId, command.amount(), normalizeCurrency(command.currency())));
    }

    @CommandHandler
    public void handle(DebitAccountCommand command) {
        ensureActivated();
        ensurePositive(command.amount());
        if (balance.compareTo(command.amount()) < 0) {
            throw new IllegalArgumentException("Le solde du compte est insuffisant.");
        }
        AggregateLifecycle.apply(new AccountDebitedEvent(accountId, command.amount(), normalizeCurrency(command.currency())));
    }

    @CommandHandler
    public void handle(UpdateAccountStatusCommand command) {
        if (command.status() == null) throw new IllegalArgumentException("Le statut est obligatoire.");
        if (status == command.status()) throw new IllegalArgumentException("Le compte possède déjà ce statut.");
        AggregateLifecycle.apply(new AccountStatusUpdatedEvent(accountId, command.status()));
    }

    @EventSourcingHandler
    public void on(AccountCreatedEvent event) {
        accountId = event.accountId();
        balance = event.initialBalance();
        status = event.status();
    }

    @EventSourcingHandler
    public void on(AccountActivatedEvent event) { status = event.status(); }

    @EventSourcingHandler
    public void on(AccountCreditedEvent event) { balance = balance.add(event.amount()); }

    @EventSourcingHandler
    public void on(AccountDebitedEvent event) { balance = balance.subtract(event.amount()); }

    @EventSourcingHandler
    public void on(AccountStatusUpdatedEvent event) { status = event.status(); }

    private void ensureActivated() {
        if (status != AccountStatus.ACTIVATED) throw new IllegalStateException("Le compte " + accountId + " n'est pas activé.");
    }

    private static void ensurePositive(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Le montant de l'opération doit être strictement positif.");
    }

    private static String normalizeCurrency(String currency) {
        if (currency == null || currency.isBlank()) throw new IllegalArgumentException("La devise est obligatoire.");
        return currency.toUpperCase();
    }
}
