package pet.alexander.accounts_service.data.model;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.CreationTimestamp;
import pet.alexander.accounts_service.data.constant.AccountOperationType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "account_operations")
@Data
public class AccountOperations {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false)
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 16)
    private AccountOperationType accountOperationType;

    @Column(name = "amount", nullable = false)
    private BigDecimal amount;

    @Column(name = "balanceAfter", nullable = false)
    private BigDecimal balanceAfter;

    @Column(name = "transfer_id", nullable = false)
    private UUID transferId;

    @Column(name = "description",length = 255)
    private String description;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        createdAt = Instant.now();
    }
}
