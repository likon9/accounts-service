package pet.alexander.accounts_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pet.alexander.accounts_service.dto.request.OperationRequestDto;
import pet.alexander.accounts_service.dto.request.ReverseRequestDto;
import pet.alexander.accounts_service.dto.response.AccountOperationResponseDto;
import pet.alexander.accounts_service.service.AccountOperationService;

import java.util.UUID;

@Tag(name = "Account operations", description = "Переводы между счетами")
@RestController
@RequestMapping("/api/v1/internal/accounts")
@RequiredArgsConstructor
public class AccountOperationController {

    private final AccountOperationService accountOperationService;

    @Operation(summary = "Списание по счета")
    @PostMapping("/{accountId}/debit")
    public ResponseEntity<AccountOperationResponseDto> debit(
            @PathVariable UUID accountId,
            @Valid @RequestBody OperationRequestDto request) {
        return ResponseEntity.ok(accountOperationService.debit(accountId, request));
    }

    @Operation(summary = "Пополнение счета")
    @PostMapping("/{accountId}/credit")
    public ResponseEntity<AccountOperationResponseDto> credit(
            @PathVariable UUID accountId,
            @Valid @RequestBody OperationRequestDto request) {
        return ResponseEntity.ok(accountOperationService.credit(accountId, request));
    }

    @Operation(summary = "Отмена перевода")
    @PostMapping("/{accountId}/reverse")
    public ResponseEntity<AccountOperationResponseDto> reverse(
            @PathVariable UUID accountId,
            @Valid @RequestBody ReverseRequestDto request) {
        return ResponseEntity.ok(accountOperationService.reverse(accountId, request));
    }
}