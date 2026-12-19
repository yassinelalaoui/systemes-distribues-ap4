package ma.lamhamdi.cqrs.command.controllers;

import ma.lamhamdi.cqrs.command.commands.AddAccountCommand;
import ma.lamhamdi.cqrs.command.commands.CreditAccountCommand;
import ma.lamhamdi.cqrs.command.commands.DebitAccountCommand;
import ma.lamhamdi.cqrs.command.commands.UpdateAccountStatusCommand;
import ma.lamhamdi.cqrs.command.dto.AccountOperationRequest;
import ma.lamhamdi.cqrs.command.dto.AddAccountRequest;
import ma.lamhamdi.cqrs.command.dto.UpdateAccountStatusRequest;
import ma.lamhamdi.cqrs.common.events.AccountCreatedEvent;
import org.axonframework.commandhandling.gateway.CommandGateway;
import org.axonframework.eventsourcing.eventstore.EventStore;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/commands")
public class AccountCommandController {
    private final CommandGateway commandGateway;
    private final EventStore eventStore;

    public AccountCommandController(CommandGateway commandGateway, EventStore eventStore) {
        this.commandGateway = commandGateway;
        this.eventStore = eventStore;
    }

    @PostMapping("/account/add")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> addAccount(@RequestBody AddAccountRequest request) {
        String accountId = UUID.randomUUID().toString();
        return commandGateway.send(new AddAccountCommand(accountId, request.initialBalance(), request.currency()))
                .thenApply(ignored -> accountId);
    }

    @PostMapping("/account/credit")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> creditAccount(@RequestBody AccountOperationRequest request) {
        return commandGateway.send(new CreditAccountCommand(request.accountId(), request.amount(), request.currency()))
                .thenApply(ignored -> request.accountId());
    }

    @PostMapping("/account/debit")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> debitAccount(@RequestBody AccountOperationRequest request) {
        return commandGateway.send(new DebitAccountCommand(request.accountId(), request.amount(), request.currency()))
                .thenApply(ignored -> request.accountId());
    }

    @PutMapping("/account/updateStatus")
    @ResponseStatus(HttpStatus.ACCEPTED)
    public CompletableFuture<String> updateStatus(@RequestBody UpdateAccountStatusRequest request) {
        return commandGateway.send(new UpdateAccountStatusCommand(request.accountId(), request.status()))
                .thenApply(ignored -> request.accountId());
    }

    @GetMapping("/events/{accountId}")
    public List<Object> events(@PathVariable String accountId) {
        try {
            return eventStore.readEvents(accountId).asStream().map(message -> (Object) message.getPayload()).toList();
        } catch (RuntimeException exception) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucun événement trouvé pour ce compte.", exception);
        }
    }
}
