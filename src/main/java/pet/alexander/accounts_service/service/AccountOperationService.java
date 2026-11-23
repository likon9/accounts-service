package pet.alexander.accounts_service.service;

import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Pageable;
import pet.alexander.accounts_service.data.constant.AccountOperationType;
import pet.alexander.accounts_service.dto.request.OperationRequestDto;
import pet.alexander.accounts_service.dto.request.ReverseRequestDto;
import pet.alexander.accounts_service.dto.response.AccountOperationResponseDto;
import pet.alexander.accounts_service.dto.response.PageResponseDto;

import java.time.Instant;
import java.util.UUID;

public interface AccountOperationService {
    @Nullable PageResponseDto<AccountOperationResponseDto> getAccountTransactions(UUID accountId, Instant from, Instant to, AccountOperationType type, Pageable pageable);

    @Nullable AccountOperationResponseDto debit(UUID accountId, @Valid OperationRequestDto request);

    @Nullable AccountOperationResponseDto credit(UUID accountId, @Valid OperationRequestDto request);

    @Nullable AccountOperationResponseDto reverse(UUID accountId, @Valid ReverseRequestDto request);
}
