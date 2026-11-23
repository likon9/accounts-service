package pet.alexander.accounts_service.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import pet.alexander.accounts_service.data.model.AccountOperation;
import pet.alexander.accounts_service.dto.response.AccountOperationResponseDto;

@Mapper(componentModel = "spring")
public interface AccountOperationMapper {

    @Mapping(source = "account.accountId", target = "accountId")
    AccountOperationResponseDto toResponse(AccountOperation operation);
}
