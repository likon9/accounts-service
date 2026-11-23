package pet.alexander.accounts_service.service;

import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import pet.alexander.accounts_service.data.constant.AccountStatus;
import pet.alexander.accounts_service.data.constant.Currency;
import pet.alexander.accounts_service.dto.request.BlockAccountRequestDto;
import pet.alexander.accounts_service.dto.request.CreateAccountRequestDto;
import pet.alexander.accounts_service.dto.response.AccountResponseDto;

import java.util.List;
import java.util.UUID;

public interface AccountService {
    @Nullable AccountResponseDto createAccount(java.util.UUID customerId, @Valid CreateAccountRequestDto request);

    @Nullable List<AccountResponseDto> getCustomerAccounts(UUID customerId, AccountStatus status, Currency currency);

    @Nullable AccountResponseDto getAccount(UUID accountId);

    @Nullable AccountResponseDto blockAccount(UUID accountId, @Valid BlockAccountRequestDto request);

    @Nullable AccountResponseDto closeAccount(UUID accountId);
}
