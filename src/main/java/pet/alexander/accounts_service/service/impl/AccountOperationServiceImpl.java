package pet.alexander.accounts_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pet.alexander.accounts_service.data.constant.AccountOperationType;
import pet.alexander.accounts_service.data.constant.AccountStatus;
import pet.alexander.accounts_service.data.model.Account;
import pet.alexander.accounts_service.data.model.AccountOperation;
import pet.alexander.accounts_service.dto.request.OperationRequestDto;
import pet.alexander.accounts_service.dto.request.ReverseRequestDto;
import pet.alexander.accounts_service.dto.response.AccountOperationResponseDto;
import pet.alexander.accounts_service.dto.response.PageResponseDto;
import pet.alexander.accounts_service.exception.service.*;
import pet.alexander.accounts_service.mapper.AccountOperationMapper;
import pet.alexander.accounts_service.repository.AccountOperationRepository;
import pet.alexander.accounts_service.repository.AccountRepository;
import pet.alexander.accounts_service.service.AccountOperationService;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountOperationServiceImpl implements AccountOperationService {

    private final AccountRepository accountRepository;
    private final AccountOperationRepository accountOperationRepository;
    private final AccountOperationMapper accountOperationMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponseDto<AccountOperationResponseDto> getAccountTransactions(
            UUID accountId, Instant from, Instant to, AccountOperationType accountOperationType, Pageable pageable) {

        if (!accountRepository.existsById(accountId)) {
            throw new AccountNotFoundException(accountId);
        }
        if (from != null && to != null && from.isAfter(to)) {
            throw new IllegalArgumentException("from must not be after to");
        }

        Instant fromValue = from != null ? from : Instant.EPOCH;
        Instant toValue = to != null ? to : Instant.parse("2999-12-31T00:00:00Z");

        Page<AccountOperation> result =
                accountOperationRepository.findStatement(accountId, fromValue, toValue, accountOperationType, pageable);

        return PageResponseDto.from(result.map(accountOperationMapper::toResponse));
    }

    @Override
    @Transactional
    public AccountOperationResponseDto debit(UUID accountId, OperationRequestDto request) {

        Account account;
        account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        Optional<AccountOperation> existing = accountOperationRepository
                .findByAccount_AccountIdAndTransferIdAndAccountOperationType(
                        accountId, request.transferId(), AccountOperationType.DEBIT);
        if (existing.isPresent()) {
            return accountOperationMapper.toResponse(existing.get());
        }
        if(account.getAccountStatus() == AccountStatus.BLOCKED){
            throw new AccountAlreadyBlockedException(accountId);
        }
        if(account.getAccountStatus() == AccountStatus.CLOSED){
            throw new AccountAlreadyClosedException(accountId);
        }
        if (account.getBalance().compareTo(request.amount()) < 0) {
            throw new InsufficientFundsException(accountId);
        }
        if (account.getCurrency() != request.currency()) {
            throw new CurrencyMismatchException(accountId);
        }
        BigDecimal newBalance = account.getBalance().subtract(request.amount());
        account.setBalance(newBalance);

        AccountOperation operation = AccountOperation.builder()
                .account(account)
                .accountOperationType(AccountOperationType.DEBIT)
                .amount(request.amount())
                .balanceAfter(newBalance)
                .transferId(request.transferId())
                .description(request.description())
                .build();

        return accountOperationMapper.toResponse(accountOperationRepository.save(operation));
    }

    @Override
    @Transactional
    public AccountOperationResponseDto credit(UUID accountId, OperationRequestDto request) {

        Account account;
        account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        Optional<AccountOperation> existing = accountOperationRepository
                .findByAccount_AccountIdAndTransferIdAndAccountOperationType(
                        accountId, request.transferId(), AccountOperationType.CREDIT);
        if (existing.isPresent()) {
            return accountOperationMapper.toResponse(existing.get());
        }
        if(account.getAccountStatus() == AccountStatus.CLOSED){
            throw new AccountAlreadyClosedException(accountId);
        }
        if (account.getCurrency() != request.currency()) {
            throw new CurrencyMismatchException(accountId);
        }
        BigDecimal newBalance = account.getBalance().add(request.amount());
        account.setBalance(newBalance);

        AccountOperation operation = AccountOperation.builder()
                .account(account)
                .accountOperationType(AccountOperationType.CREDIT)
                .amount(request.amount())
                .balanceAfter(newBalance)
                .transferId(request.transferId())
                .description(request.description())
                .build();

        return accountOperationMapper.toResponse(accountOperationRepository.save(operation));
    }

    @Override
    @Transactional
    public AccountOperationResponseDto reverse(UUID accountId, ReverseRequestDto request) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        Optional<AccountOperation> existing = accountOperationRepository
                .findByAccount_AccountIdAndTransferIdAndAccountOperationType(
                        accountId, request.transferId(), AccountOperationType.REVERSAL);
        if (existing.isPresent()) {
            return accountOperationMapper.toResponse(existing.get());
        }

        if (request.accountOperationType() == AccountOperationType.REVERSAL) {
            throw new IllegalArgumentException("operationType must be DEBIT or CREDIT");
        }

        AccountOperation original = accountOperationRepository
                .findByAccount_AccountIdAndTransferIdAndAccountOperationType(
                        accountId, request.transferId(), request.accountOperationType())
                .orElseThrow(() -> new OperationNotFoundException(request.transferId()));

        if (account.getAccountStatus() == AccountStatus.CLOSED) {
            throw new AccountAlreadyClosedException(accountId);
        }

        BigDecimal newBalance;
        if (original.getAccountOperationType() == AccountOperationType.DEBIT) {
            newBalance = account.getBalance().add(original.getAmount());
        } else {
            if (account.getBalance().compareTo(original.getAmount()) < 0) {
                throw new InsufficientFundsException(accountId);
            }
            newBalance = account.getBalance().subtract(original.getAmount());
        }
        account.setBalance(newBalance);

        AccountOperation reversal = AccountOperation.builder()
                .account(account)
                .accountOperationType(AccountOperationType.REVERSAL)
                .amount(original.getAmount())
                .balanceAfter(newBalance)
                .transferId(request.transferId())
                .description("Reversal of " + original.getAccountOperationType() + ": " + request.reason())
                .build();

        return accountOperationMapper.toResponse(accountOperationRepository.save(reversal));
    }
}
