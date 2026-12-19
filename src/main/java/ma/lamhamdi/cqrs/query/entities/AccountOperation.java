package ma.lamhamdi.cqrs.query.entities;

import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.lamhamdi.cqrs.common.model.OperationType;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "account_operation")
@Getter @Setter @Builder
@NoArgsConstructor @AllArgsConstructor
public class AccountOperation {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Instant operationDate;
    private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    private OperationType type;
    private String currency;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "account_id", nullable = false)
    @JsonIgnore
    private Account account;

    public String getAccountId() { return account == null ? null : account.getId(); }

    public static AccountOperation empty() {
        return new AccountOperation(null, null, null, null, null, null);
    }
}
