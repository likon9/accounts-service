package pet.alexander.accounts_service.service;

import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import pet.alexander.accounts_service.dto.request.CreateCustomerRequestDto;
import pet.alexander.accounts_service.dto.request.UpdateCustomerRequestDto;
import pet.alexander.accounts_service.dto.response.CustomerResponseDto;

import java.util.UUID;

public interface CustomerService {
    @Nullable CustomerResponseDto createCustomer(CreateCustomerRequestDto request);

    @Nullable CustomerResponseDto getCustomer(UUID customerId);

    @Nullable CustomerResponseDto updateCustomer(UUID customerId, @Valid UpdateCustomerRequestDto request);
}
