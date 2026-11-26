package pet.alexander.accounts_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pet.alexander.accounts_service.data.constant.AccountOperationType;
import pet.alexander.accounts_service.data.constant.AccountStatus;
import pet.alexander.accounts_service.data.constant.Currency;
import pet.alexander.accounts_service.dto.response.AccountOperationResponseDto;
import pet.alexander.accounts_service.dto.request.BlockAccountRequestDto;
import pet.alexander.accounts_service.dto.request.CreateAccountRequestDto;
import pet.alexander.accounts_service.dto.response.PageResponseDto;
import pet.alexander.accounts_service.dto.response.AccountResponseDto;
import pet.alexander.accounts_service.service.AccountOperationService;
import pet.alexander.accounts_service.service.AccountService;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Tag(name = "Accounts", description = "Управляет счетами")
@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class AccountController {

    private final AccountService accountService;
    private final AccountOperationService accountOperationService;

    @Operation(summary = "Создание счета")
    @PostMapping("/customers/{customerId}/accounts")
    public ResponseEntity<AccountResponseDto> createAccount(
            @PathVariable UUID customerId,
            @Valid @RequestBody CreateAccountRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(accountService.createAccount(customerId, request));
    }

    @Operation(summary = "Получение списка счетов клиента")
    @GetMapping("/customers/{customerId}/accounts")
    public ResponseEntity<List<AccountResponseDto>> getCustomerAccounts(
            @PathVariable UUID customerId,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(required = false) Currency currency) {
        return ResponseEntity.ok(accountService.getCustomerAccounts(customerId, status, currency));
    }

    @Operation(summary = "Получение счета по идентификатору")
    @GetMapping("/accounts/{accountId}")
    public ResponseEntity<AccountResponseDto> getAccount(
            @PathVariable UUID accountId) {
        return ResponseEntity.ok(accountService.getAccount(accountId));
    }

    @Operation(summary = "Блокировка счета")
    @PostMapping("/accounts/{accountId}/block")
    public ResponseEntity<AccountResponseDto> blockAccount(
            @PathVariable UUID accountId,
            @Valid @RequestBody BlockAccountRequestDto request) {
        return ResponseEntity.ok(accountService.blockAccount(accountId, request));
    }

    @Operation(summary = "Закрытие счета")
    @PostMapping("/accounts/{accountId}/close")
    public ResponseEntity<AccountResponseDto> closeAccount(
            @PathVariable UUID accountId) {
        return ResponseEntity.ok(accountService.closeAccount(accountId));
    }

    @Operation(summary = "Выписка по счету")
    @GetMapping("/accounts/{accountId}/transactions")
    public ResponseEntity<PageResponseDto<AccountOperationResponseDto>> getAccountTransactions(
            @PathVariable UUID accountId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant to,
            @RequestParam(required = false) AccountOperationType type,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(accountOperationService.getAccountTransactions(accountId, from, to, type, pageable));
    }
}
