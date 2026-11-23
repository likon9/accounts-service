package pet.alexander.accounts_service.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import pet.alexander.accounts_service.data.constant.Currency;

import java.math.BigDecimal;
import java.util.UUID;

public record OperationRequestDto(
        @NotNull UUID transferId,
        @NotNull @DecimalMin("0.01") @Digits(integer = 15, fraction = 2) BigDecimal amount,
        @NotNull Currency currency,
        @Size(max = 255) String description
) {}
