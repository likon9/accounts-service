package pet.alexander.accounts_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pet.alexander.accounts_service.data.model.Account;
import pet.alexander.accounts_service.dto.response.AccountResponseDto;

@Mapper(componentModel = "spring")
public interface AccountMapper {

    @Mapping(source = "customer.customerId", target = "customerId")
    @Mapping(source = "accountStatus", target = "status")
    AccountResponseDto toResponse(Account account);
}