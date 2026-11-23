package pet.alexander.accounts_service.repository;

import jakarta.validation.constraints.NotNull;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pet.alexander.accounts_service.data.constant.AccountOperationType;
import pet.alexander.accounts_service.data.model.AccountOperation;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountOperationRepository extends JpaRepository<AccountOperation, UUID> {

    @Query("""
        select o from AccountOperation o
        where o.account.accountId = :accountId
          and o.createdAt >= :from
          and o.createdAt < :to
          and (:type is null or o.accountOperationType = :type)
        """)
    Page<AccountOperation> findStatement(
            @Param("accountId") UUID accountId,
            @Param("from") Instant from,
            @Param("to") Instant to,
            @Param("type") AccountOperationType type,
            Pageable pageable);

    Optional<AccountOperation> findByAccount_AccountIdAndTransferIdAndAccountOperationType(
            UUID accountId, UUID transferId, AccountOperationType type);
}
