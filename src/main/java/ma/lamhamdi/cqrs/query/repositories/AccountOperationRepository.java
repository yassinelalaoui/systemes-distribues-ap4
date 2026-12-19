package ma.lamhamdi.cqrs.query.repositories;

import ma.lamhamdi.cqrs.query.entities.AccountOperation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountOperationRepository extends JpaRepository<AccountOperation, Long> {
    List<AccountOperation> findByAccount_IdOrderByOperationDateDesc(String accountId);
}
