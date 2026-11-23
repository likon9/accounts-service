package pet.alexander.accounts_service.dto.request;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateCustomerRequestDto(
        @Size(min = 1, max = 100) String firstName,
        @Size(min = 1, max = 100) String lastName,
        @Pattern(regexp = "^\\+[1-9]\\d{1,14}$") String phone,
        @Past LocalDate birthDate
) {
    @JsonIgnore
    @AssertTrue(message = "Нужно передать хотя бы одно поле для обновления")
    public boolean isAnyFieldPresent() {
        return firstName != null || lastName != null || phone != null || birthDate != null;
    }
}
