package pet.alexander.accounts_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import pet.alexander.accounts_service.data.constant.AccountStatus;
import pet.alexander.accounts_service.data.constant.Currency;
import pet.alexander.accounts_service.data.model.Account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AccountRepository extends JpaRepository<Account, UUID> {

    boolean existsByNumber(String number);

    @Query("""
            select a from Account a
            where a.customer.customerId = :customerId
              and (:status is null or a.accountStatus = :status)
              and (:currency is null or a.currency = :currency)
            """)
    List<Account> findByCustomerAndFilters(
            @Param("customerId") UUID customerId,
            @Param("status") AccountStatus status,
            @Param("currency") Currency currency);
}
