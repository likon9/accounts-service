package pet.alexander.accounts_service.exception.service;

import lombok.Getter;
import pet.alexander.accounts_service.exception.ErrorCode;

@Getter
public class EmailAlreadyExistsException extends RuntimeException {

    private final ErrorCode errorCode;

    public EmailAlreadyExistsException(ErrorCode errorCode) {
        super(errorCode.getTitle());
        this.errorCode = errorCode;
    }

    public EmailAlreadyExistsException(ErrorCode errorCode, String detail) {
        super(detail);
        this.errorCode = errorCode;
    }
}
