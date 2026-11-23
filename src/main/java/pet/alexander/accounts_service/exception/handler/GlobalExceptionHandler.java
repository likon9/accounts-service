package pet.alexander.accounts_service.exception.handler;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import pet.alexander.accounts_service.exception.ErrorResponseDto;
import pet.alexander.accounts_service.exception.ErrorStatus;
import pet.alexander.accounts_service.exception.service.*;

import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EmailAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDto> handleEmailAlreadyExistsException(EmailAlreadyExistsException ex) {
        log.warn("Клиент с таким email уже существует: {}", ex.getEmail());
        ErrorStatus errorStatus = ErrorStatus.EMAIL_ALREADY_EXISTS;
        return ResponseEntity
                .status(errorStatus.getStatus())
                .body(new ErrorResponseDto(errorStatus.getTitle()));
    }

    @ExceptionHandler(CustomerNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleCustomerNotFoundException(CustomerNotFoundException ex) {
        log.warn("Клиент с id не найден: {}",ex.getCustomerId());
        ErrorStatus errorStatus = ErrorStatus.CUSTOMER_NOT_FOUND;
        return ResponseEntity
                .status(errorStatus.getStatus())
                .body(new ErrorResponseDto(errorStatus.getTitle()));
    }

    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleAccountNotFoundException(AccountNotFoundException ex) {
        log.warn("Счет с таким id не найден: {}", ex.getAccountId());
        ErrorStatus errorStatus = ErrorStatus.ACCOUNT_NOT_FOUND;
        return ResponseEntity
                .status(errorStatus.getStatus())
                .body(new ErrorResponseDto(errorStatus.getTitle()));
    }

    @ExceptionHandler(AccountAlreadyBlockedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccountAlreadyBlockedException(AccountAlreadyBlockedException ex) {
        log.warn("Счет с таким id уже заблокирован: {}", ex.getAccountId());
        ErrorStatus errorStatus = ErrorStatus.ACCOUNT_ALREADY_BLOCKED;
        return ResponseEntity
                .status(errorStatus.getStatus())
                .body(new ErrorResponseDto(errorStatus.getTitle()));
    }

    @ExceptionHandler(AccountAlreadyClosedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccountAlreadyClosedException(AccountAlreadyClosedException ex) {
        log.warn("Счет с таким id закрыт: {}", ex.getAccountId());
        ErrorStatus errorStatus = ErrorStatus.ACCOUNT_CLOSED;
        return ResponseEntity
                .status(errorStatus.getStatus())
                .body(new ErrorResponseDto(errorStatus.getTitle()));
    }

    @ExceptionHandler(AccountBalanceNotZeroException.class)
    public ResponseEntity<ErrorResponseDto> handleAccountBalanceNotZeroException(AccountBalanceNotZeroException ex) {
        log.warn("Баланс счёта не равен 0.00 : {}", ex.getAccountId());
        ErrorStatus errorStatus = ErrorStatus.ACCOUNT_BALANCE_NOT_ZERO;
        return ResponseEntity
                .status(errorStatus.getStatus())
                .body(new ErrorResponseDto(errorStatus.getTitle()));
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<ErrorResponseDto> handleInsufficientFundsException(InsufficientFundsException ex) {
        log.warn("Недостаточно средств на счёте : {}", ex.getAccountId());
        ErrorStatus errorStatus = ErrorStatus.INSUFFICIENT_FUNDS;
        return ResponseEntity
                .status(errorStatus.getStatus())
                .body(new ErrorResponseDto(errorStatus.getTitle()));
    }

    @ExceptionHandler(CurrencyMismatchException.class)
    public ResponseEntity<ErrorResponseDto> handleCurrencyMismatchException(CurrencyMismatchException ex) {
        log.warn("Валюта запроса не совпадает с валютой счёта : {}", ex.getAccountId());
        ErrorStatus errorStatus = ErrorStatus.INSUFFICIENT_FUNDS;
        return ResponseEntity
                .status(errorStatus.getStatus())
                .body(new ErrorResponseDto(errorStatus.getTitle()));
    }

    @ExceptionHandler(OperationNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleOperationNotFoundException(OperationNotFoundException ex) {
        log.warn("Исходная операция по этому переводу не найдена : {}", ex.getTransferId());
        ErrorStatus errorStatus = ErrorStatus.OPERATION_NOT_FOUND;
        return ResponseEntity
                .status(errorStatus.getStatus())
                .body(new ErrorResponseDto(errorStatus.getTitle()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponseDto> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .collect(Collectors.joining("; "));
        log.warn("Ошибка валидации: {}", message);
        ErrorStatus errorStatus = ErrorStatus.VALIDATION_ERROR;
        return ResponseEntity.status(errorStatus.getStatus()).body(new ErrorResponseDto(message));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponseDto> handleNotReadable(HttpMessageNotReadableException ex) {
        log.warn("Тело запроса не разобрано: {}", ex.getMessage());
        ErrorStatus errorStatus = ErrorStatus.VALIDATION_ERROR;
        return ResponseEntity.status(errorStatus.getStatus())
                .body(new ErrorResponseDto("Некорректное тело запроса"));
    }


}
