package pet.alexander.accounts_service.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pet.alexander.accounts_service.data.constant.AccountOperationType;

import java.util.UUID;

public record ReverseRequestDto(
        @NotNull UUID transferId,
        @NotNull AccountOperationType accountOperationType,
        @NotBlank @Size(max = 200) String reason
) {}
