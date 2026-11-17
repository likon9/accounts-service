package pet.alexander.accounts_service.dto.response;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record CustomerResponseDto(
        UUID id,
        String firstName,
        String lastName,
        String email,
        String phone,
        LocalDate birthDate,
        Instant createdAt
) {}