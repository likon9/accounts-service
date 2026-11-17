package pet.alexander.accounts_service.service.impl;

import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import pet.alexander.accounts_service.data.model.Customer;
import pet.alexander.accounts_service.dto.request.CreateCustomerRequestDto;
import pet.alexander.accounts_service.dto.response.CustomerResponseDto;
import pet.alexander.accounts_service.repository.CustomerRepository;
import pet.alexander.accounts_service.service.CustomerService;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;

    @Override
    public @Nullable CustomerResponseDto createCustomer(CreateCustomerRequestDto request) {

        if(customerRepository.findByEmail(request.email())){
            throw new BusinessException(ErrorCode.EMAIL_ALREADY_EXISTS);
        }

        Customer customer = new Customer();

        customer.setFirstName(request.firstName());
        customer.setLastName(request.lastName());
        customer.setEmail(request.email());
        customer.setPhone(request.phone());
        customer.setBirthDate(request.birthDate());

        customerRepository.save(customer);

        return null;
    }
}
