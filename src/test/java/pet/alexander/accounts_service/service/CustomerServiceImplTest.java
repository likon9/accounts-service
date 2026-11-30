package pet.alexander.accounts_service.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pet.alexander.accounts_service.data.model.Customer;
import pet.alexander.accounts_service.dto.request.CreateCustomerRequestDto;
import pet.alexander.accounts_service.dto.request.UpdateCustomerRequestDto;
import pet.alexander.accounts_service.dto.response.CustomerResponseDto;
import pet.alexander.accounts_service.exception.service.CustomerNotFoundException;
import pet.alexander.accounts_service.exception.service.EmailAlreadyExistsException;
import pet.alexander.accounts_service.mapper.CustomerMapper;
import pet.alexander.accounts_service.repository.CustomerRepository;
import pet.alexander.accounts_service.service.impl.CustomerServiceImpl;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomerServiceImplTest {

    @Mock
    private CustomerRepository customerRepository;

    @Mock
    private CustomerMapper customerMapper;

    @InjectMocks
    private CustomerServiceImpl customerService;

    private final CreateCustomerRequestDto request = new CreateCustomerRequestDto(
            "Ivan",
            "Petrov",
            "ivan@example.com",
            "+375291234567",
            LocalDate.of(1995, 4, 12));

    @Test
    void createCustomer_duplicateEmail_throwsAndDoesNotSave() {
        when(customerRepository.existsByEmail("ivan@example.com")).thenReturn(true);

        assertThrows(EmailAlreadyExistsException.class,
                () -> customerService.createCustomer(request));

        verify(customerRepository, never()).save(any());
    }

    @Test
    void createCustomer_success_savesAndReturnsResponse() {
        Customer entity = new Customer();
        CustomerResponseDto response = new CustomerResponseDto(
                UUID.randomUUID(),
                "Ivan",
                "Petrov",
                "ivan@example.com",
                "+375291234567",
                LocalDate.of(1995, 4, 12),
                Instant.now());

        when(customerRepository.existsByEmail("ivan@example.com")).thenReturn(false);
        when(customerMapper.toEntity(request)).thenReturn(entity);
        when(customerRepository.save(entity)).thenReturn(entity);
        when(customerMapper.toResponse(entity)).thenReturn(response);

        CustomerResponseDto result = customerService.createCustomer(request);

        assertSame(response, result);
        verify(customerRepository).save(entity);
    }

    @Test
    void getCustomer_found_returnsResponse() {
        UUID id = UUID.randomUUID();
        Customer entity = new Customer();
        CustomerResponseDto response = new CustomerResponseDto(
                id, "Ivan",
                "Petrov",
                "ivan@example.com",
                "+375291234567",
                LocalDate.of(1995, 4, 12),
                Instant.now());

        when(customerRepository.findById(id)).thenReturn(Optional.of(entity));
        when(customerMapper.toResponse(entity)).thenReturn(response);

        assertSame(response, customerService.getCustomer(id));
    }

    @Test
    void getCustomer_notFound_throws() {
        UUID id = UUID.randomUUID();
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class, () -> customerService.getCustomer(id));
    }

    @Test
    void updateCustomer_notFound_throwsAndDoesNotUpdate() {
        UUID id = UUID.randomUUID();
        UpdateCustomerRequestDto update = new UpdateCustomerRequestDto(
                "Petr",
                null,
                null,
                null);
        when(customerRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(CustomerNotFoundException.class,
                () -> customerService.updateCustomer(id, update));

        verify(customerMapper, never()).updateEntity(any(), any());
    }

    @Test
    void updateCustomer_success_updatesEntityAndReturnsResponse() {
        UUID id = UUID.randomUUID();
        Customer entity = new Customer();
        UpdateCustomerRequestDto update = new UpdateCustomerRequestDto("Petr",
                null,
                null,
                null);
        CustomerResponseDto response = new CustomerResponseDto(
                id, "Petr",
                "Petrov",
                "ivan@example.com",
                "+375291234567",
                LocalDate.of(1995, 4, 12),
                Instant.now());

        when(customerRepository.findById(id)).thenReturn(Optional.of(entity));
        when(customerMapper.toResponse(entity)).thenReturn(response);

        CustomerResponseDto result = customerService.updateCustomer(id, update);

        verify(customerMapper).updateEntity(update, entity);
        assertSame(response, result);
    }
}
