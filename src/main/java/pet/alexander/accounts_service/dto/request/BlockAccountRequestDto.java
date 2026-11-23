package pet.alexander.accounts_service.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BlockAccountRequestDto(
        @NotNull @Size(min = 1, max = 255)String reason
) {}
