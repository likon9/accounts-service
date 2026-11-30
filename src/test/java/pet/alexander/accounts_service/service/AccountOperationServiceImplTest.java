package pet.alexander.accounts_service.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import pet.alexander.accounts_service.data.constant.AccountOperationType;
import pet.alexander.accounts_service.data.constant.AccountStatus;
import pet.alexander.accounts_service.data.constant.Currency;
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
import pet.alexander.accounts_service.service.impl.AccountOperationServiceImpl;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountOperationServiceImplTest {

    @Mock private AccountRepository accountRepository;
    @Mock private AccountOperationRepository accountOperationRepository;
    @Mock private AccountOperationMapper accountOperationMapper;

    @InjectMocks private AccountOperationServiceImpl service;

    private final UUID accountId = UUID.randomUUID();
    private final UUID transferId = UUID.randomUUID();

    // ---------- вспомогательные методы ----------

    private Account account(AccountStatus status, String balance) {
        return Account.builder()
                .accountId(accountId)
                .currency(Currency.BYN)
                .balance(new BigDecimal(balance))
                .accountStatus(status)
                .build();
    }

    private AccountOperation operation(AccountOperationType type, String amount) {
        return AccountOperation.builder()
                .accountOperationType(type)
                .amount(new BigDecimal(amount))
                .transferId(transferId)
                .build();
    }

    private OperationRequestDto request(String amount, Currency currency) {
        return new OperationRequestDto(transferId, new BigDecimal(amount), currency, "test");
    }

    private ReverseRequestDto reverseRequest(AccountOperationType type) {
        return new ReverseRequestDto(transferId, type, "Credit step failed");
    }

    private void givenAccount(Account acc) {
        when(accountRepository.findById(accountId)).thenReturn(Optional.of(acc));
    }

    private void givenSavePassesThrough(AccountOperationResponseDto response) {
        when(accountOperationRepository.save(any(AccountOperation.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(accountOperationMapper.toResponse(any(AccountOperation.class))).thenReturn(response);
    }

    // операция с этим transferId и типом уже есть в базе
    private void givenExisting(AccountOperationType type, AccountOperation op) {
        when(accountOperationRepository
                .findByAccount_AccountIdAndTransferIdAndAccountOperationType(accountId, transferId, type))
                .thenReturn(Optional.of(op));
    }

    // компенсации по этому transferId ещё нет
    private void givenNoReversal() {
        when(accountOperationRepository
                .findByAccount_AccountIdAndTransferIdAndAccountOperationType(
                        accountId, transferId, AccountOperationType.REVERSAL))
                .thenReturn(Optional.empty());
    }

    // reverse сначала ищет готовую компенсацию (REVERSAL), потом исходную операцию
    private void givenOriginalOperation(AccountOperationType type, AccountOperation op) {
        givenNoReversal();
        givenExisting(type, op);
    }

    private void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "expected " + expected + " but was " + actual);
    }

    // ---------- debit ----------

    @Test
    void debit_success_decreasesBalanceAndSavesOperation() {
        Account acc = account(AccountStatus.ACTIVE, "1000.00");
        AccountOperationResponseDto response = mock(AccountOperationResponseDto.class);
        givenAccount(acc);
        givenSavePassesThrough(response);

        AccountOperationResponseDto result = service.debit(accountId, request("150.75", Currency.BYN));

        assertMoney("849.25", acc.getBalance());
        ArgumentCaptor<AccountOperation> captor = ArgumentCaptor.forClass(AccountOperation.class);
        verify(accountOperationRepository).save(captor.capture());
        AccountOperation saved = captor.getValue();
        assertEquals(AccountOperationType.DEBIT, saved.getAccountOperationType());
        assertMoney("150.75", saved.getAmount());
        assertMoney("849.25", saved.getBalanceAfter());
        assertEquals(transferId, saved.getTransferId());
        assertSame(acc, saved.getAccount());
        assertSame(response, result);
    }

    @Test
    void debit_repeatWithSameTransferId_returnsExistingAndDoesNotDebitTwice() {
        Account acc = account(AccountStatus.ACTIVE, "849.25");
        AccountOperation existing = operation(AccountOperationType.DEBIT, "150.75");
        AccountOperationResponseDto response = mock(AccountOperationResponseDto.class);
        givenAccount(acc);
        givenExisting(AccountOperationType.DEBIT, existing);
        when(accountOperationMapper.toResponse(existing)).thenReturn(response);

        AccountOperationResponseDto result = service.debit(accountId, request("150.75", Currency.BYN));

        assertSame(response, result);
        assertMoney("849.25", acc.getBalance());
        verify(accountOperationRepository, never()).save(any());
    }

    @Test
    void debit_insufficientFunds_throwsAndKeepsBalance() {
        Account acc = account(AccountStatus.ACTIVE, "100.00");
        givenAccount(acc);

        assertThrows(InsufficientFundsException.class,
                () -> service.debit(accountId, request("150.75", Currency.BYN)));

        assertMoney("100.00", acc.getBalance());
        verify(accountOperationRepository, never()).save(any());
    }

    @Test
    void debit_exactBalance_isAllowed() {
        Account acc = account(AccountStatus.ACTIVE, "150.75");
        givenAccount(acc);
        givenSavePassesThrough(mock(AccountOperationResponseDto.class));

        service.debit(accountId, request("150.75", Currency.BYN));

        assertMoney("0.00", acc.getBalance());
    }

    @Test
    void debit_blockedAccount_throws() {
        givenAccount(account(AccountStatus.BLOCKED, "1000.00"));

        // если в debit у тебя для блокировки другое исключение, замени класс
        assertThrows(AccountAlreadyBlockedException.class,
                () -> service.debit(accountId, request("10.00", Currency.BYN)));

        verify(accountOperationRepository, never()).save(any());
    }

    @Test
    void debit_closedAccount_throws() {
        givenAccount(account(AccountStatus.CLOSED, "0.00"));

        assertThrows(AccountAlreadyClosedException.class,
                () -> service.debit(accountId, request("10.00", Currency.BYN)));
    }

    @Test
    void debit_currencyMismatch_throws() {
        givenAccount(account(AccountStatus.ACTIVE, "1000.00"));

        assertThrows(CurrencyMismatchException.class,
                () -> service.debit(accountId, request("10.00", Currency.USD)));
    }

    @Test
    void debit_accountNotFound_throws() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> service.debit(accountId, request("10.00", Currency.BYN)));
    }

    // ---------- credit ----------

    @Test
    void credit_success_increasesBalanceAndSavesOperation() {
        Account acc = account(AccountStatus.ACTIVE, "100.00");
        AccountOperationResponseDto response = mock(AccountOperationResponseDto.class);
        givenAccount(acc);
        givenSavePassesThrough(response);

        AccountOperationResponseDto result = service.credit(accountId, request("50.00", Currency.BYN));

        assertMoney("150.00", acc.getBalance());
        ArgumentCaptor<AccountOperation> captor = ArgumentCaptor.forClass(AccountOperation.class);
        verify(accountOperationRepository).save(captor.capture());
        assertEquals(AccountOperationType.CREDIT, captor.getValue().getAccountOperationType());
        assertMoney("150.00", captor.getValue().getBalanceAfter());
        assertSame(response, result);
    }

    @Test
    void credit_repeatWithSameTransferId_returnsExistingAndDoesNotCreditTwice() {
        Account acc = account(AccountStatus.ACTIVE, "150.00");
        AccountOperation existing = operation(AccountOperationType.CREDIT, "50.00");
        AccountOperationResponseDto response = mock(AccountOperationResponseDto.class);
        givenAccount(acc);
        givenExisting(AccountOperationType.CREDIT, existing);
        when(accountOperationMapper.toResponse(existing)).thenReturn(response);

        AccountOperationResponseDto result = service.credit(accountId, request("50.00", Currency.BYN));

        assertSame(response, result);
        assertMoney("150.00", acc.getBalance());
        verify(accountOperationRepository, never()).save(any());
    }

    @Test
    void credit_blockedAccount_isAllowed() {
        Account acc = account(AccountStatus.BLOCKED, "100.00");
        givenAccount(acc);
        givenSavePassesThrough(mock(AccountOperationResponseDto.class));

        service.credit(accountId, request("50.00", Currency.BYN));

        assertMoney("150.00", acc.getBalance());
    }

    @Test
    void credit_closedAccount_throws() {
        givenAccount(account(AccountStatus.CLOSED, "0.00"));

        assertThrows(AccountAlreadyClosedException.class,
                () -> service.credit(accountId, request("50.00", Currency.BYN)));
    }

    @Test
    void credit_currencyMismatch_throws() {
        givenAccount(account(AccountStatus.ACTIVE, "100.00"));

        assertThrows(CurrencyMismatchException.class,
                () -> service.credit(accountId, request("50.00", Currency.EUR)));
    }

    @Test
    void credit_accountNotFound_throws() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> service.credit(accountId, request("50.00", Currency.BYN)));
    }

    // ---------- reverse ----------

    @Test
    void reverse_debit_returnsMoneyAndSavesReversal() {
        Account acc = account(AccountStatus.ACTIVE, "849.25");
        AccountOperationResponseDto response = mock(AccountOperationResponseDto.class);
        givenAccount(acc);
        givenOriginalOperation(AccountOperationType.DEBIT, operation(AccountOperationType.DEBIT, "150.75"));
        givenSavePassesThrough(response);

        AccountOperationResponseDto result =
                service.reverse(accountId, reverseRequest(AccountOperationType.DEBIT));

        assertMoney("1000.00", acc.getBalance());
        ArgumentCaptor<AccountOperation> captor = ArgumentCaptor.forClass(AccountOperation.class);
        verify(accountOperationRepository).save(captor.capture());
        AccountOperation saved = captor.getValue();
        assertEquals(AccountOperationType.REVERSAL, saved.getAccountOperationType());
        assertMoney("150.75", saved.getAmount());
        assertMoney("1000.00", saved.getBalanceAfter());
        assertEquals("Reversal of DEBIT: Credit step failed", saved.getDescription());
        assertSame(response, result);
    }

    @Test
    void reverse_credit_takesMoneyBack() {
        Account acc = account(AccountStatus.ACTIVE, "150.00");
        givenAccount(acc);
        givenOriginalOperation(AccountOperationType.CREDIT, operation(AccountOperationType.CREDIT, "50.00"));
        givenSavePassesThrough(mock(AccountOperationResponseDto.class));

        service.reverse(accountId, reverseRequest(AccountOperationType.CREDIT));

        assertMoney("100.00", acc.getBalance());
    }

    @Test
    void reverse_credit_notEnoughMoney_throws() {
        Account acc = account(AccountStatus.ACTIVE, "10.00");
        givenAccount(acc);
        givenOriginalOperation(AccountOperationType.CREDIT, operation(AccountOperationType.CREDIT, "50.00"));

        assertThrows(InsufficientFundsException.class,
                () -> service.reverse(accountId, reverseRequest(AccountOperationType.CREDIT)));

        assertMoney("10.00", acc.getBalance());
        verify(accountOperationRepository, never()).save(any());
    }

    @Test
    void reverse_repeat_returnsExistingReversalAndDoesNotReverseTwice() {
        Account acc = account(AccountStatus.ACTIVE, "1000.00");
        AccountOperation existing = operation(AccountOperationType.REVERSAL, "150.75");
        AccountOperationResponseDto response = mock(AccountOperationResponseDto.class);
        givenAccount(acc);
        givenExisting(AccountOperationType.REVERSAL, existing);
        when(accountOperationMapper.toResponse(existing)).thenReturn(response);

        AccountOperationResponseDto result =
                service.reverse(accountId, reverseRequest(AccountOperationType.DEBIT));

        assertSame(response, result);
        assertMoney("1000.00", acc.getBalance());
        verify(accountOperationRepository, never()).save(any());
    }

    @Test
    void reverse_originalOperationNotFound_throws() {
        givenAccount(account(AccountStatus.ACTIVE, "1000.00"));

        assertThrows(OperationNotFoundException.class,
                () -> service.reverse(accountId, reverseRequest(AccountOperationType.DEBIT)));
    }

    @Test
    void reverse_operationTypeReversal_throws() {
        givenAccount(account(AccountStatus.ACTIVE, "1000.00"));

        assertThrows(IllegalArgumentException.class,
                () -> service.reverse(accountId, reverseRequest(AccountOperationType.REVERSAL)));
    }

    @Test
    void reverse_blockedAccount_isAllowed() {
        Account acc = account(AccountStatus.BLOCKED, "849.25");
        givenAccount(acc);
        givenOriginalOperation(AccountOperationType.DEBIT, operation(AccountOperationType.DEBIT, "150.75"));
        givenSavePassesThrough(mock(AccountOperationResponseDto.class));

        service.reverse(accountId, reverseRequest(AccountOperationType.DEBIT));

        assertMoney("1000.00", acc.getBalance());
    }

    @Test
    void reverse_closedAccount_throws() {
        givenAccount(account(AccountStatus.CLOSED, "0.00"));
        givenOriginalOperation(AccountOperationType.DEBIT, operation(AccountOperationType.DEBIT, "150.75"));

        assertThrows(AccountAlreadyClosedException.class,
                () -> service.reverse(accountId, reverseRequest(AccountOperationType.DEBIT)));
    }

    @Test
    void reverse_accountNotFound_throws() {
        when(accountRepository.findById(accountId)).thenReturn(Optional.empty());

        assertThrows(AccountNotFoundException.class,
                () -> service.reverse(accountId, reverseRequest(AccountOperationType.DEBIT)));
    }

    // ---------- выписка ----------

    @Test
    void getAccountTransactions_accountNotFound_throws() {
        when(accountRepository.existsById(accountId)).thenReturn(false);

        assertThrows(AccountNotFoundException.class, () ->
                service.getAccountTransactions(accountId, null, null, null, PageRequest.of(0, 20)));
    }

    @Test
    void getAccountTransactions_fromAfterTo_throws() {
        when(accountRepository.existsById(accountId)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
                service.getAccountTransactions(accountId,
                        Instant.parse("2026-12-01T00:00:00Z"),
                        Instant.parse("2026-11-01T00:00:00Z"),
                        null, PageRequest.of(0, 20)));
    }

    @Test
    void getAccountTransactions_withoutDates_usesWideRangeAndMapsPage() {
        Pageable pageable = PageRequest.of(0, 20);
        AccountOperation op = operation(AccountOperationType.DEBIT, "10.00");
        AccountOperationResponseDto response = mock(AccountOperationResponseDto.class);

        when(accountRepository.existsById(accountId)).thenReturn(true);
        when(accountOperationRepository.findStatement(
                eq(accountId), eq(Instant.EPOCH), any(Instant.class), eq(AccountOperationType.DEBIT), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(op), pageable, 1));
        when(accountOperationMapper.toResponse(op)).thenReturn(response);

        PageResponseDto<AccountOperationResponseDto> result = service.getAccountTransactions(
                accountId, null, null, AccountOperationType.DEBIT, pageable);

        assertEquals(1, result.content().size());
        assertSame(response, result.content().get(0));
        assertEquals(1, result.totalElements());
    }
}