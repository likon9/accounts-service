package pet.alexander.accounts_service.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ErrorStatus {
    VALIDATION_ERROR(HttpStatus.BAD_REQUEST, "Validation failed"),
    UNAUTHORIZED(HttpStatus.UNAUTHORIZED, "Unauthorized"),
    FORBIDDEN(HttpStatus.FORBIDDEN, "Forbidden"),
    CUSTOMER_NOT_FOUND(HttpStatus.NOT_FOUND, "Customer not found"),
    ACCOUNT_NOT_FOUND(HttpStatus.NOT_FOUND, "Account not found"),
    OPERATION_NOT_FOUND(HttpStatus.NOT_FOUND, "Operation not found"),
    EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "Email already exists"),
    ACCOUNT_ALREADY_BLOCKED(HttpStatus.CONFLICT, "Account is already blocked"),
    ACCOUNT_BLOCKED(HttpStatus.CONFLICT, "Account is blocked"),
    ACCOUNT_CLOSED(HttpStatus.CONFLICT, "Account is closed"),
    ACCOUNT_BALANCE_NOT_ZERO(HttpStatus.CONFLICT, "Account balance is not zero"),
    CONCURRENT_UPDATE(HttpStatus.CONFLICT, "Concurrent update conflict"),
    INSUFFICIENT_FUNDS(HttpStatus.UNPROCESSABLE_ENTITY, "Insufficient funds"),
    CURRENCY_MISMATCH(HttpStatus.UNPROCESSABLE_ENTITY, "Currency mismatch"),
    INTERNAL_ERROR(HttpStatus.INTERNAL_SERVER_ERROR, "Internal error");

    private final HttpStatus status;
    private final String title;
}
