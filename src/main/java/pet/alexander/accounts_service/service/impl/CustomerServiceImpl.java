package pet.alexander.accounts_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pet.alexander.accounts_service.data.model.Customer;
import pet.alexander.accounts_service.dto.request.CreateCustomerRequestDto;
import pet.alexander.accounts_service.dto.request.UpdateCustomerRequestDto;
import pet.alexander.accounts_service.dto.response.CustomerResponseDto;
import pet.alexander.accounts_service.exception.service.CustomerNotFoundException;
import pet.alexander.accounts_service.exception.service.EmailAlreadyExistsException;
import pet.alexander.accounts_service.mapper.CustomerMapper;
import pet.alexander.accounts_service.repository.CustomerRepository;
import pet.alexander.accounts_service.service.CustomerService;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    private final CustomerMapper customerMapper;

    @Override
    @Transactional
    public CustomerResponseDto createCustomer(CreateCustomerRequestDto request) {
        if (customerRepository.existsByEmail(request.email())) {
            throw new EmailAlreadyExistsException(request.email());
        }
        Customer saved = customerRepository.save(customerMapper.toEntity(request));
        return customerMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerResponseDto getCustomer(UUID customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        return customerMapper.toResponse(customer);
    }

    @Override
    @Transactional
    public CustomerResponseDto updateCustomer(UUID customerId, UpdateCustomerRequestDto request) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(() -> new CustomerNotFoundException(customerId));
        customerMapper.updateEntity(request, customer);
        return customerMapper.toResponse(customer);
    }
}
