package ma.lamhamdi.cqrs.query.controllers;

import ma.lamhamdi.cqrs.query.dto.GetAccountByIdQuery;
import ma.lamhamdi.cqrs.query.dto.GetAccountStatementQuery;
import ma.lamhamdi.cqrs.query.dto.GetAllAccountsQuery;
import ma.lamhamdi.cqrs.query.dto.WatchEventQuery;
import ma.lamhamdi.cqrs.query.entities.Account;
import ma.lamhamdi.cqrs.query.entities.AccountOperation;
import org.axonframework.messaging.responsetypes.ResponseTypes;
import org.axonframework.queryhandling.QueryGateway;
import org.axonframework.queryhandling.SubscriptionQueryResult;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import java.util.List;

@RestController
@RequestMapping("/queries")
public class AccountQueryController {
    private final QueryGateway queryGateway;
    public AccountQueryController(QueryGateway queryGateway) { this.queryGateway = queryGateway; }

    @GetMapping("/accounts")
    public List<Account> allAccounts() {
        return queryGateway.query(new GetAllAccountsQuery(), ResponseTypes.multipleInstancesOf(Account.class)).join();
    }

    @GetMapping("/account/{accountId}")
    public Account account(@PathVariable String accountId) {
        return queryGateway.query(new GetAccountByIdQuery(accountId), ResponseTypes.instanceOf(Account.class)).join();
    }

    @GetMapping("/account/{accountId}/operations")
    public List<AccountOperation> statement(@PathVariable String accountId) {
        return queryGateway.query(new GetAccountStatementQuery(accountId), ResponseTypes.multipleInstancesOf(AccountOperation.class)).join();
    }

    @GetMapping(value = "/account/{accountId}/watch", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<AccountOperation> watch(@PathVariable String accountId) {
        SubscriptionQueryResult<AccountOperation, AccountOperation> subscription = queryGateway.subscriptionQuery(
                new WatchEventQuery(accountId), ResponseTypes.instanceOf(AccountOperation.class), ResponseTypes.instanceOf(AccountOperation.class));
        return Flux.concat(subscription.initialResult(), Flux.from(subscription.updates()))
                .doFinally(signal -> subscription.close());
    }
}
