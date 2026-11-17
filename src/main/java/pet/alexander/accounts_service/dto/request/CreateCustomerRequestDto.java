package pet.alexander.accounts_service.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record CreateCustomerRequestDto(
        @NotBlank @Size(max = 100) String firstName,
        @NotBlank @Size(max = 100) String lastName,
        @NotBlank @Email @Size(max = 254) String email,
        @NotBlank @Pattern(regexp = "^\\+[1-9]\\d{1,14}$") String phone,
        @NotNull @Past LocalDate birthDate
) {}
