package pet.alexander.accounts_service.dto.request;

import jakarta.validation.constraints.NotNull;
import pet.alexander.accounts_service.data.constant.Currency;

public record CreateAccountRequestDto(
        @NotNull Currency currency
) {}
