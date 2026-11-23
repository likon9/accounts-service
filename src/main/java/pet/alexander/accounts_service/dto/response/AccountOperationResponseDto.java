package pet.alexander.accounts_service.dto.response;

import pet.alexander.accounts_service.data.constant.AccountOperationType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AccountOperationResponseDto(
        UUID accountOperationId,
        UUID accountId,
        AccountOperationType accountOperationType,
        BigDecimal amount,
        BigDecimal balanceAfter,
        UUID transferId,
        String description,
        Instant createdAt
) {}