package pet.alexander.accounts_service.mapper;

import org.mapstruct.*;
import pet.alexander.accounts_service.data.model.Customer;
import pet.alexander.accounts_service.dto.request.CreateCustomerRequestDto;
import pet.alexander.accounts_service.dto.request.UpdateCustomerRequestDto;
import pet.alexander.accounts_service.dto.response.CustomerResponseDto;

@Mapper(componentModel = "spring")
public interface CustomerMapper {

    @Mapping(target = "customerId", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Customer toEntity(CreateCustomerRequestDto request);

    CustomerResponseDto toResponse(Customer customer);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "customerId", ignore = true)
    @Mapping(target = "email", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    void updateEntity(UpdateCustomerRequestDto request, @MappingTarget Customer customer);
}
