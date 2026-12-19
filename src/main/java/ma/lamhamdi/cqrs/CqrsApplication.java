package ma.lamhamdi.cqrs;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

@SpringBootApplication
@EntityScan(basePackages = {
        "ma.lamhamdi.cqrs",
        "org.axonframework.eventhandling.tokenstore.jpa",
        "org.axonframework.eventsourcing.eventstore.jpa"
})
public class CqrsApplication {
    public static void main(String[] args) {
        SpringApplication.run(CqrsApplication.class, args);
    }
}
