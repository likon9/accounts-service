package pet.alexander.accounts_service.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import pet.alexander.accounts_service.data.model.AccountOperation;

import java.util.UUID;

@Repository
public interface AccountOperationRepository extends JpaRepository<AccountOperation, UUID> {
}
