package pet.alexander.accounts_service.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pet.alexander.accounts_service.data.constant.AccountStatus;
import pet.alexander.accounts_service.data.constant.Currency;
import pet.alexander.accounts_service.data.model.Account;
import pet.alexander.accounts_service.data.model.Customer;
import pet.alexander.accounts_service.dto.request.BlockAccountRequestDto;
import pet.alexander.accounts_service.dto.request.CreateAccountRequestDto;
import pet.alexander.accounts_service.dto.response.AccountResponseDto;
import pet.alexander.accounts_service.exception.service.*;
import pet.alexander.accounts_service.mapper.AccountMapper;
import pet.alexander.accounts_service.repository.AccountRepository;
import pet.alexander.accounts_service.repository.CustomerRepository;
import pet.alexander.accounts_service.service.impl.AccountServiceImpl;
import pet.alexander.accounts_service.util.AccountNumberGenerator;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private AccountMapper accountMapper;

    @Mock
    private AccountNumberGenerator accountNumberGenerator;

    @InjectMocks
    private AccountServiceImpl accountService;

    private final UUID accountId = UUID.randomUUID();
    private final UUID customerId = UUID.randomUUID();

    private Account account(AccountStatus status, BigDecimal balance) {
        return Account.builder()
                .accountId(accountId)
                .currency(Currency.BYN)
                .balance(balance)
                .accountStatus(status)
                .build();
    }

    @Test
    void createAccount_customerNotFound_throwsAndDoesNotSave() {
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> accountService.createAccount(customerId, new CreateAccountRequestDto(Currency.BYN)));

        verify(accountRepository, never()).save(any());
    }

    @Test
    void createAccount_success_savesActiveAccountWithZeroBalance() {
        Customer customer = new Customer();
        AccountResponseDto response = mock(AccountResponseDto.class);

        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        when(accountNumberGenerator.generate()).thenReturn("12345678901234567890");
        when(accountRepository.existsByNumber("12345678901234567890")).thenReturn(false);
        when(accountRepository.save(any(Account.class))).thenAnswer(inv -> inv.getArgument(0));
        when(accountMapper.toResponse(any(Account.class))).thenReturn(response);

        AccountResponseDto result =
                accountService.createAccount(customerId, new CreateAccountRequestDto(Currency.USD));

        ArgumentCaptor<Account> captor = ArgumentCaptor.forClass(Account.class);
        verify(accountRepository).save(captor.capture());
        Account saved = captor.getValue();
        assertSame(customer, saved.getCustomer());
        assertEquals("12345678901234567890", saved.getNumber());
        assertEquals(Currency.USD, saved.getCurrency());
        assertEquals(AccountStatus.ACTIVE, saved.getAccountStatus());
        assertEquals(0, BigDecimal.ZERO.compareTo(saved.getBalance()));
         assertSame(response, result);
    }

    @Test
    void getCustomerAccounts_customerNotFound_throws() {
        when(customerRepository.existsById(customerId)).thenReturn(false);

        assertThrows(CustomerNotFoundException.class,
                () -> accountService.getCustomerAccounts(customerId, null, null));

        verify(accountRepository, never()).findByCustomerAndFilters(any(), any(), any());
    }

    @Test
    void getCustomerAccounts_passesFiltersAndMapsResult() {
        Account acc = account(AccountStatus.ACTIVE, BigDecimal.ZERO);
        AccountResponseDto response = mock(AccountResponseDto.class);

        when(customerRepository.existsById(customerId)).thenReturn(true);
        when(accountRepository.findByCustomerAndFilters(customerId, AccountStatus.ACTIVE, Currency.BYN))
                .thenReturn(List.of(acc));
        when(accountMapper.toResponse(acc)).thenReturn(response);

        List<AccountResponseDto> result =
                accountService.getCustomerAccounts(customerId, AccountStatus.ACTIVE, Currency.BYN);

        assertEquals(1, result.size());
        assertSame(response, result.get(0));
    }

    @Test
    void getAccount_found_returnsResponse() {
        Account acc = account(AccountStatus.ACTIVE, BigDecimal.TEN);
        AccountResponseDto response = mock(AccountResponseDto.class);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(acc));
        when(accountMapper.toResponse(acc)).thenReturn(response);

        assertSame(response, accountService.getAccount(accountId));
    }

    @Test
    void getAccount_notFound_throws() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.getAccount(accountId));
    }

    @Test
    void blockAccount_success_setsStatusAndReason() {
        Account acc = account(AccountStatus.ACTIVE, BigDecimal.TEN);
        AccountResponseDto response = mock(AccountResponseDto.class);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(acc));
        when(accountMapper.toResponse(any())).thenReturn(response);

        AccountResponseDto result =
                accountService.blockAccount(accountId, new BlockAccountRequestDto("Suspicious activity"));

        assertEquals(AccountStatus.BLOCKED, acc.getAccountStatus());
        assertEquals("Suspicious activity", acc.getBlockReason());
        assertSame(response, result);
    }

    @Test
    void blockAccount_alreadyBlocked_throwsAndKeepsOldReason() {
        Account acc = account(AccountStatus.BLOCKED, BigDecimal.TEN);
        acc.setBlockReason("Old reason");
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(acc));

        assertThrows(AccountAlreadyBlockedException.class,
                () -> accountService.blockAccount(accountId, new BlockAccountRequestDto("New reason")));

        assertEquals("Old reason", acc.getBlockReason());
    }

    @Test
    void blockAccount_closed_throws() {
        Account acc = account(AccountStatus.CLOSED, BigDecimal.ZERO);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(acc));

        assertThrows(AccountAlreadyClosedException.class,
                () -> accountService.blockAccount(accountId, new BlockAccountRequestDto("Reason")));

        assertEquals(AccountStatus.CLOSED, acc.getAccountStatus());
    }

    @Test
    void blockAccount_notFound_throws() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> accountService.blockAccount(accountId, new BlockAccountRequestDto("Reason")));
    }

    @Test
    void closeAccount_zeroBalance_closes() {
        Account acc = account(AccountStatus.ACTIVE, new BigDecimal("0.0000"));
        AccountResponseDto response = mock(AccountResponseDto.class);

        when(accountRepository.findById(accountId)).thenReturn(Optional.of(acc));
        when(accountMapper.toResponse(any())).thenReturn(response);

        AccountResponseDto result = accountService.closeAccount(accountId);

        assertEquals(AccountStatus.CLOSED, acc.getAccountStatus());
        assertSame(response, result);
    }

    @Test
    void closeAccount_nonZeroBalance_throwsAndStaysActive() {
        Account acc = account(AccountStatus.ACTIVE, new BigDecimal("10.00"));
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(acc));

        assertThrows(AccountBalanceNotZeroException.class, () -> accountService.closeAccount(accountId));

        assertEquals(AccountStatus.ACTIVE, acc.getAccountStatus());
    }

    @Test
    void closeAccount_alreadyClosed_throws() {
        Account acc = account(AccountStatus.CLOSED, BigDecimal.ZERO);
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(acc));

        assertThrows(AccountAlreadyClosedException.class, () -> accountService.closeAccount(accountId));
    }

    @Test
    void closeAccount_notFound_throws() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class, () -> accountService.closeAccount(accountId));
    }
}
