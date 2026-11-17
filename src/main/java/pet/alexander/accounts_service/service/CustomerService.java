package pet.alexander.accounts_service.service;

import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;
import pet.alexander.accounts_service.dto.request.CreateCustomerRequestDto;
import pet.alexander.accounts_service.dto.response.CustomerResponseDto;

public interface CustomerService {
    @Nullable CustomerResponseDto createCustomer(@Valid CreateCustomerRequestDto request);
}
