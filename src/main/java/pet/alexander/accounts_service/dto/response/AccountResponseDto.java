package pet.alexander.accounts_service.dto.response;

import pet.alexander.accounts_service.data.constant.AccountStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountResponseDto(
        UUID accountId,
        UUID customerId,
        String number,
        String currency,
        BigDecimal balance,
        AccountStatus status,
        String blockReason,
        Instant createdAt,
        Instant updatedAt
) {}
