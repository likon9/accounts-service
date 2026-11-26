package pet.alexander.accounts_service.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pet.alexander.accounts_service.dto.request.CreateCustomerRequestDto;
import pet.alexander.accounts_service.dto.request.UpdateCustomerRequestDto;
import pet.alexander.accounts_service.dto.response.CustomerResponseDto;
import pet.alexander.accounts_service.service.CustomerService;

import java.util.UUID;

@Tag(name = "Customers", description = "Управление клиентами")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final CustomerService customerService;

    @Operation(summary = "Создание клиента")
    @PostMapping
    public ResponseEntity<CustomerResponseDto> createCustomer(
            @Valid @RequestBody CreateCustomerRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(customerService.createCustomer(request));
    }

    @Operation(summary = "Получение клиента")
    @GetMapping("/{customerId}")
    public ResponseEntity<CustomerResponseDto> getCustomer(@PathVariable UUID customerId) {
        return ResponseEntity.ok(customerService.getCustomer(customerId));
    }

    @Operation(summary = "Обновление клиента")
    @PatchMapping("/{customerId}")
    public ResponseEntity<CustomerResponseDto> updateCustomer(
            @PathVariable UUID customerId,
            @Valid @RequestBody UpdateCustomerRequestDto request) {
        return ResponseEntity.ok(customerService.updateCustomer(customerId, request));
    }

}
