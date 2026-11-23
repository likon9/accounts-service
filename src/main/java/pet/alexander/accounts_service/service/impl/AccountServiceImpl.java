package pet.alexander.accounts_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pet.alexander.accounts_service.data.constant.AccountStatus;
import pet.alexander.accounts_service.data.constant.Currency;
import pet.alexander.accounts_service.data.model.Account;
import pet.alexander.accounts_service.data.model.Customer;
import pet.alexander.accounts_service.dto.request.BlockAccountRequestDto;
import pet.alexander.accounts_service.dto.request.CreateAccountRequestDto;
import pet.alexander.accounts_service.dto.response.AccountResponseDto;
import pet.alexander.accounts_service.exception.service.*;
import pet.alexander.accounts_service.mapper.AccountMapper;
import pet.alexander.accounts_service.mapper.AccountOperationMapper;
import pet.alexander.accounts_service.repository.AccountOperationRepository;
import pet.alexander.accounts_service.repository.AccountRepository;
import pet.alexander.accounts_service.repository.CustomerRepository;
import pet.alexander.accounts_service.service.AccountService;
import pet.alexander.accounts_service.util.AccountNumberGenerator;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final CustomerRepository customerRepository;
    private final AccountMapper accountMapper;
    private final AccountNumberGenerator accountNumberGenerator;

    @Override
    @Transactional
    public AccountResponseDto createAccount(UUID customerId, CreateAccountRequestDto request) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));

        String number = accountNumberGenerator.generate();
        accountRepository.existsByNumber(number);

        Account account = Account.builder()
                .customer(customer)
                .number(number)
                .currency(request.currency())
                .balance(BigDecimal.ZERO)
                .accountStatus(AccountStatus.ACTIVE)
                .build();

        return accountMapper.toResponse(accountRepository.save(account));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponseDto> getCustomerAccounts(
            UUID customerId, AccountStatus status, Currency currency) {

        if (!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException(customerId);
        }

        return accountRepository.findByCustomerAndFilters(customerId, status, currency).stream()
                .map(accountMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponseDto getAccount(UUID accountId) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        return accountMapper.toResponse(account);
    }

    @Override
    @Transactional
    public AccountResponseDto blockAccount(UUID accountId, BlockAccountRequestDto request) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        if(account.getAccountStatus() == AccountStatus.BLOCKED){
            throw new AccountAlreadyBlockedException(accountId);
        }
        if(account.getAccountStatus() == AccountStatus.CLOSED){
            throw new AccountAlreadyClosedException(accountId);
        }

        account.setAccountStatus(AccountStatus.BLOCKED);
        account.setBlockReason(request.reason());

        return accountMapper.toResponse(account);
    }

    @Override
    @Transactional
    public AccountResponseDto closeAccount(UUID accountId) {

        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));

        if(account.getAccountStatus() == AccountStatus.CLOSED) {
            throw new AccountAlreadyClosedException(accountId);
        }
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new AccountBalanceNotZeroException(accountId);
        }

            account.setAccountStatus(AccountStatus.CLOSED);

            return accountMapper.toResponse(account);
    }

}
